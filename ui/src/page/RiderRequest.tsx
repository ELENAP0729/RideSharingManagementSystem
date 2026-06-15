import { useState, useEffect } from 'react';
import { useForm, Controller } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import clsx from 'classnames';
import { Link } from 'react-router-dom';

import { apiClientObject } from '../tokenManagement.ts';

const rideRequestSchema = z.object({
    pickupAddress: z.string().min(5, 'Please enter a valid pickup address'),
    pickupPostcode: z
        .string()
        .length(4, 'Postcode must be 4 digits')
        .regex(/^\d{4}$/, 'Postcode must contain only digits'),
    destinationAddress: z.string().min(5, 'Please enter a valid destination address'),
    destinationPostcode: z
        .string()
        .length(4, 'Postcode must be 4 digits')
        .regex(/^\d{4}$/, 'Postcode must contain only digits'),
    requestedTime: z.string().optional(),
});

type RideRequestForm = z.infer<typeof rideRequestSchema>;

type RideStatus = 'REQUESTED' | 'ACCEPTED' | 'ENROUTE' | 'COMPLETED' | 'CANCELLED';

interface BackendRide {
  id: number;
  pickupLocation: number;
  dropOffLocation: number;
  fare: number;
  rideStatus: number; // 0-4
  requestedTime: string;
}

interface Ride {
  id: number;
  pickupLocation: number;
  destination: number;
  fareEstimate: number;
  requestedTime: string;
  status: RideStatus;
}

const rideStatusMap: Record<number, RideStatus> = {
  0: 'REQUESTED',
  1: 'ACCEPTED',
  2: 'ENROUTE',
  3: 'COMPLETED',
  4: 'CANCELLED',
};


const MOCK_WALLET_BALANCE = 150.0;

export function RequestRidePage() {
    const [step, setStep] = useState('form' as 'form' | 'confirmation' | 'viewRides');
    const [fare, setFare] = useState(0 as number);
    const [formData, setFormData] = useState(null as RideRequestForm | null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null as string | null);
    const [success, setSuccess] = useState(null as string | null);
    const [rides, setRides] = useState([] as Ride[]);
    const [cancelingRideId, setCancelingRideId] = useState(null as number | null);
    const [balance, setBalance] = useState(0.0);

    const {
        control,
        handleSubmit,
        formState: { errors },
    } = useForm<RideRequestForm>({
        resolver: zodResolver(rideRequestSchema),
        defaultValues: {
            pickupAddress: '',
            pickupPostcode: '',
            destinationAddress: '',
            destinationPostcode: '',
            requestedTime: '', 
        },
        mode: 'onChange',
    });

    // Fetch rider's rides
    const fetchRides = async () => {
        try {
            setLoading(true);
            setError(null);

            const data: BackendRide[] = await apiClientObject.doCall(
                                                                    '/rider/ride', 'GET', 
                                                                    undefined, undefined,
                                                                    {}
                                                                );

            const mappedRides: Ride[] = data.map(r => ({
                id: r.id,
                pickupLocation: r.pickupLocation,
                destination: r.dropOffLocation,
                fareEstimate: r.fare,
                requestedTime: r.requestedTime,
                status: rideStatusMap[r.rideStatus] || 'REQUESTED',
            }));

            setRides(mappedRides);
        } catch (err) {
            const errorMessage = err instanceof Error ? err.message : 'Failed to load rides';
            setError(errorMessage);
            console.error('Error fetching rides:', err);
        } finally {
            setLoading(false);
        }
    };

    // Calculate fare based on postcodes
    const calculateFare = (pickupPostcode: string, destinationPostcode: string): number => {
        const pickupCode = parseInt(pickupPostcode, 10);
        const destCode = parseInt(destinationPostcode, 10);

        if (pickupCode === 3045 || destCode === 3045) return 60.0;
        if (pickupCode < 3000 || pickupCode > 3999 || destCode < 3000 || destCode > 3999) return 500.0;

        const isPickupRegional = !(pickupCode >= 3000 && pickupCode <= 3299);
        const isDestRegional = !(destCode >= 3000 && destCode <= 3299);
        if (isPickupRegional || isDestRegional) return 220.0;

        return 40.0;
    };

    const onSubmit = (data: RideRequestForm) => {
        try {
            const calculatedFare = calculateFare(data.pickupPostcode, data.destinationPostcode);
            setFare(calculatedFare);
            setFormData(data);
            setStep('confirmation');
            setError(null);
        } catch {
            setError('Failed to calculate fare. Please try again.');
        }
    };

    const handleConfirmRide = async () => {
        if (!formData) return;

        setLoading(true);
        setError(null);

        try {
            const queryParams = {
                pickupLocation: formData.pickupPostcode,
                dropoffLocation: formData.destinationPostcode,
                requestedTime: formData.requestedTime.replace('T', ' '),
            };

            const balanceResponse = await apiClientObject.doCall(
                                                            "/rider/wallet/view", 
                                                            'GET',
                                                            undefined, 
                                                            undefined, 
                                                            {}
                                                        );


                                                        
            console.log(`Retrieved balance: ${balanceResponse.balance}`);
            

            if (fare > balanceResponse.balance) {
                throw new Error(
                    `Insufficient funds. Your balance is $${balance.toFixed(
                        2
                    )}, but fare is $${fare.toFixed(2)}.`
                );
            }

            const response = await apiClientObject.doCall(
                                                            '/rider/ride/request', 
                                                            'POST',
                                                            undefined, 
                                                            undefined, 
                                                            queryParams
                                                        );
            console.log('CONFIRM RIDE RESPONSE:', response);

            console.log('Ride requested:', { ...formData, fare });
            setSuccess('Ride requested successfully!');
            setTimeout(() => {
                setSuccess(null);
                setStep('form');
                setFormData(null);
            }, 3000);
        } catch (err: any) {
            setError(err?.message || 'Failed to request ride. Please try again.');
        } finally {
            setLoading(false);
        }
    };

    const handleCancel = () => {
        setStep('form');
        setFormData(null);
        setError(null);
    };

    
    const handleCancelRide = async (rideId: number) => {
        try {
            setCancelingRideId(rideId);
            setError(null);

         
            await apiClientObject.doCall(`/rider/ride/cancel?rideID=${rideId}`, "POST");

    
            setRides(prev =>
                prev.map(r => r.id === rideId ? { ...r, status: 'CANCELLED' } : r)
            );

            setSuccess(`Ride ${rideId} cancelled successfully!`);
            setTimeout(() => setSuccess(null), 3000);
        } catch (err) {
            const errorMessage = err instanceof Error ? err.message : 'Failed to cancel ride';
            setError(errorMessage);
            console.error('Error cancelling ride:', err);
        } finally {
            setCancelingRideId(null);
        }
    };

    const formatTime = (iso: string) =>
        new Date(iso).toLocaleString('en-US', {
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit',
        });

    return (
        <div className="container">
            <div className="card">
                <div className="header-actions">
                    <h1>Request Ride</h1>
                    <div className="header-buttons">
                        <button 
                            className="btn secondary small"
                            onClick={() => {
                                setStep('viewRides');
                                fetchRides();
                            }}
                        >
                            View My Rides
                        </button>
                        <Link to="/wallet" className="btn secondary small">
                            Wallet
                        </Link>
                    </div>
                </div>
                <p>Enter pickup and destination details to estimate your fare.</p>

                {error && <div className="alert error">❌ {error}</div>}
                {success && <div className="alert success">✅ {success}</div>}

                {step === 'form' ? (
                    <form onSubmit={handleSubmit(onSubmit)} noValidate>
                        {/* Pickup Section */}
                        <div className="section-header">
                            <h3>Pickup Location</h3>
                        </div>

                        <Controller
                            name="pickupAddress"
                            control={control}
                            render={({ field }) => (
                                <div className="field">
                                    <label>Address</label>
                                    <input
                                        type="text"
                                        {...field}
                                        placeholder="Enter pickup address"
                                        aria-invalid={!!errors.pickupAddress}
                                        className={clsx({ invalid: !!errors.pickupAddress })}
                                    />
                                    {errors.pickupAddress && <span className="err">{errors.pickupAddress.message}</span>}
                                </div>
                            )}
                        />

                        <Controller
                            name="pickupPostcode"
                            control={control}
                            render={({ field }) => (
                                <div className="field">
                                    <label>Postcode</label>
                                    <input
                                        type="text"
                                        {...field}
                                        maxLength={4}
                                        placeholder="e.g. 3000"
                                        aria-invalid={!!errors.pickupPostcode}
                                        className={clsx({ invalid: !!errors.pickupPostcode })}
                                    />
                                    {errors.pickupPostcode && <span className="err">{errors.pickupPostcode.message}</span>}
                                </div>
                            )}
                        />

                        <div className="section-header">
                            <h3>Requested Time</h3>
                        </div>
                        <Controller
                            name="requestedTime"
                            control={control}
                            render={({ field }) => (
                                <div className="field">
                                    <label>Requested Time</label>
                                    <input
                                        type="datetime-local"
                                        {...field}
                                        value={field.value || ''}
                                        aria-invalid={!!errors.requestedTime}
                                        className={clsx({ invalid: !!errors.requestedTime })}
                                    />
                                    {errors.requestedTime && <span className="err">{errors.requestedTime.message}</span>}
                                </div>
                            )}
                        />

                        {/* Destination Section */}
                        <div className="section-header" style={{ marginTop: '24px' }}>
                            <h3>Destination</h3>
                        </div>

                        <Controller
                            name="destinationAddress"
                            control={control}
                            render={({ field }) => (
                                <div className="field">
                                    <label>Address</label>
                                    <input
                                        type="text"
                                        {...field}
                                        placeholder="Enter destination address"
                                        aria-invalid={!!errors.destinationAddress}
                                        className={clsx({ invalid: !!errors.destinationAddress })}
                                    />
                                    {errors.destinationAddress && <span className="err">{errors.destinationAddress.message}</span>}
                                </div>
                            )}
                        />

                        <Controller
                            name="destinationPostcode"
                            control={control}
                            render={({ field }) => (
                                <div className="field">
                                    <label>Postcode</label>
                                    <input
                                        type="text"
                                        {...field}
                                        maxLength={4}
                                        placeholder="e.g. 3100"
                                        aria-invalid={!!errors.destinationPostcode}
                                        className={clsx({ invalid: !!errors.destinationPostcode })}
                                    />
                                    {errors.destinationPostcode && <span className="err">{errors.destinationPostcode.message}</span>}
                                </div>
                            )}
                        />

                        <div className="actions">
                            <button type="submit">Calculate Fare</button>
                        </div>
                    </form>
                ) : step === 'confirmation' ? (
                    <div className="confirmation-section">
                        <h2>Fare Confirmation</h2>
                        <div className="fare-details">
                            <div className="detail-row">
                                <span className="label">Pickup:</span>
                                <div className="address-details">
                                    <div>{formData?.pickupAddress}</div>
                                    <div className="postcode">Postcode: {formData?.pickupPostcode}</div>
                                </div>
                            </div>
                            <div className="detail-row">
                                <span className="label">Destination:</span>
                                <div className="address-details">
                                    <div>{formData?.destinationAddress}</div>
                                    <div className="postcode">Postcode: {formData?.destinationPostcode}</div>
                                </div>
                            </div>
                            <div className="detail-row">
                                <span className="label">Estimated Fare:</span>
                                <span className="value fare-amount">${fare.toFixed(2)}</span>
                            </div>
                            <div className="detail-row">
                                <span className="label">Your Balance:</span>
                                <span className="value">${balance.toFixed(2)}</span>
                            </div>
                        </div>

                        <div className="actions" style={{ justifyContent: 'center', gap: '12px' }}>
                            <button type="button" className="btn ghost" onClick={handleCancel} disabled={loading}>
                                Cancel
                            </button>
                            <button type="button" onClick={handleConfirmRide} disabled={loading}>
                                {loading ? 'Requesting...' : 'Confirm Ride'}
                            </button>
                        </div>
                    </div>
                ) : (
                    // View Rides Section
                    <div className="view-rides-section">
                        <div className="header-actions">
                            <h2>My Rides</h2>
                            <button 
                                className="btn ghost small"
                                onClick={() => setStep('form')}
                            >
                                ← Back to Request
                            </button>
                        </div>
                        
                        {loading ? (
                            <p>Loading rides...</p>
                        ) : rides.length === 0 ? (
                            <div className="alert info" style={{ textAlign: 'center', padding: '24px' }}>
                                <h3>📭 No Rides Found</h3>
                                <p>You haven't requested any rides yet.</p>
                            </div>
                        ) : (
                            <div className="rides-list">
                                {rides
                                    .filter(r => r.status !== 'COMPLETED' && r.status !== 'CANCELLED')
                                    .map(ride => (
                                        <div key={ride.id} className="ride-card">
                                            <div className="ride-header">
                                                <div className="ride-id">Ride #{ride.id}</div>
                                                <div className="requested-time">{formatTime(ride.requestedTime)}</div>
                                            </div>

                                            <div className="ride-details">
                                                <div className="location-pair">
                                                    <div className="location pickup">
                                                        <span className="location-label">Pickup:</span>
                                                        <span className="location-address">{ride.pickupLocation}</span>
                                                    </div>
                                                    <div className="location destination">
                                                        <span className="location-label">Destination:</span>
                                                        <span className="location-address">{ride.destination}</span>
                                                    </div>
                                                </div>

                                                <div className="ride-fare">
                                                    <span className="fare-label">Fare:</span>
                                                    <span className="fare-amount">${ride.fareEstimate.toFixed(2)}</span>
                                                </div>
                                                
                                                <div className="ride-status">
                                                    <span className="status-label">Status:</span>
                                                    <span className={`status-value status-${ride.status.toLowerCase()}`}>
                                                        {ride.status}
                                                    </span>
                                                </div>
                                            </div>

                                            {ride.status === 'REQUESTED' && (
                                                <div className="ride-actions">
                                                    <button
                                                        className="btn danger"
                                                        onClick={() => handleCancelRide(ride.id)}
                                                        disabled={cancelingRideId === ride.id}
                                                    >
                                                        {cancelingRideId === ride.id ? 'Cancelling…' : 'Cancel Ride'}
                                                    </button>
                                                </div>
                                            )}
                                        </div>
                                    ))}
                            </div>
                        )}
                    </div>
                )}
            </div>
        </div>
    );
}