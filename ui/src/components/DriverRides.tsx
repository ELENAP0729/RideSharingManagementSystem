import { useState, useEffect } from 'react';
import { apiClientObject } from '../tokenManagement.ts';

type RideStatus = 'REQUESTED' | 'ACCEPTED' | 'ENROUTE' | 'COMPLETED' | 'CANCELLED';

interface BackendRide {
  id: number;
  riderEmail: string;
  pickupLocation: number;
  dropOffLocation: number;
  fare: number;
  rideStatus: number; // 0-4
  dayOfWeek: string;
  requestedTime: string;
}

interface Ride {
  id: number;
  pickupLocation: number;
  destination: number;
  fareEstimate: number;
  requestedTime: string;
  status: RideStatus;
  dayOfWeek: string;
  riderEmail: string;
}

const rideStatusMap: Record<number, RideStatus> = {
  0: 'REQUESTED',
  1: 'ACCEPTED',
  2: 'ENROUTE',
  3: 'COMPLETED',
  4: 'CANCELLED',
};

export function DriverRidesPage() {
  const [rides, setRides] = useState<Ride[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [acceptingRideId, setAcceptingRideId] = useState<number | null>(null);
  const [beginningRideId, setBeginningRideId] = useState<number | null>(null);
  const [completingRideId, setCompletingRideId] = useState<number | null>(null);

  const fetchRides = async () => {
    try {
      setLoading(true);
      setError(null);
      const responseRequested = await apiClientObject.doCall('/driver/ride/view/requested', 'GET');
      const responseActive = await apiClientObject.doCall('/driver/ride/view/accepted', 'GET'); 

      console.log('requested');
      console.log(responseRequested);
      console.log('active');
      console.log(responseActive);

      const requestedRides: BackendRide[] = responseRequested;
      const activeRides: BackendRide[] = responseActive;
      
    
      const data: BackendRide[] = [
        ...requestedRides,
        ...activeRides
      ];


      const mappedRides: Ride[] = data.map(r => ({
        id: r.id,
        riderEmail: r.riderEmail,
        pickupLocation: r.pickupLocation,
        destination: r.dropOffLocation,
        fareEstimate: r.fare,
        requestedTime: r.requestedTime,
        status: rideStatusMap[r.rideStatus] || 'REQUESTED',
        dayOfWeek: r.dayOfWeek,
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

  useEffect(() => {
    fetchRides();
  }, []);

  const handleAcceptRide = async (rideId: number) => {
    try {
        setAcceptingRideId(rideId);
        setError(null);

        // Call API using ApiClient
        await apiClientObject.doCall(`/driver/ride/accept?rideID=${rideId}`, "POST");

        // Update local state
        setRides(prev =>
            prev.map(r => r.id === rideId ? { ...r, status: 'ACCEPTED' } : r)
        );

        setSuccess(`Ride ${rideId} accepted successfully!`);
        setTimeout(() => setSuccess(null), 3000);
    } catch (err) {
        const errorMessage = err instanceof Error ? err.message : 'Failed to accept ride';
        setError(errorMessage);
        console.error('Error accepting ride:', err);
    } finally {
        setAcceptingRideId(null);
    }
  };

  // New function to begin a ride
  const handleBeginRide = async (rideId: number) => {
    try {
        setBeginningRideId(rideId);
        setError(null);

        // Call API to begin ride
        await apiClientObject.doCall(`/driver/ride/begin?rideID=${rideId}`, "POST");

        // Update local state
        setRides(prev =>
            prev.map(r => r.id === rideId ? { ...r, status: 'ENROUTE' } : r)
        );

        setSuccess(`Ride ${rideId} has begun!`);
        setTimeout(() => setSuccess(null), 3000);
    } catch (err) {
        const errorMessage = err instanceof Error ? err.message : 'Failed to begin ride';
        setError(errorMessage);
        console.error('Error beginning ride:', err);
    } finally {
        setBeginningRideId(null);
    }
  };

  // New function to complete a ride
  const handleCompleteRide = async (rideId: number) => {
    try {
        setCompletingRideId(rideId);
        setError(null);

        // Call API to complete ride
        await apiClientObject.doCall(`/driver/ride/complete?rideID=${rideId}`, "POST");

        // Update local state
        setRides(prev =>
            prev.map(r => r.id === rideId ? { ...r, status: 'COMPLETED' } : r)
        );

        setSuccess(`Ride ${rideId} completed successfully!`);
        setTimeout(() => setSuccess(null), 3000);
    } catch (err) {
        const errorMessage = err instanceof Error ? err.message : 'Failed to complete ride';
        setError(errorMessage);
        console.error('Error completing ride:', err);
    } finally {
        setCompletingRideId(null);
    }
  };

  const formatTime = (iso: string) => {
      return new Date(iso).toLocaleTimeString('en-US', {
                                                        hour: '2-digit',
                                                        minute: '2-digit',
                                                        second: '2-digit',
                                                        hour12: true // Set to false for 24-hour format
                                                      });
      }
    

  if (loading) {
    return (
      <div className="container">
        <div className="card">
          <h1>Available Rides</h1>
          <p>Loading rides…</p>
        </div>
      </div>
    );
  }

  return (
    <div className="container">
      <div className="card">
        <h1>Available Rides</h1>

        {error && <div className="alert error">❌ {error}</div>}
        {success && <div className="alert success">✅ {success}</div>}

        {rides.length === 0 ? (
          <div className="alert info" style={{ textAlign: 'center', padding: '24px' }}>
            <h3>📭 No Rides Available</h3>
            <p>There are currently no ride requests in your area.</p>
          </div>
        ) : (
          <div className="rides-list">
            {rides
              .filter(r => r.status === 'REQUESTED' || r.status === 'ACCEPTED' || r.status === 'ENROUTE')
              .map(ride => (
                <div key={ride.id} className="ride-card">
                  <div className="ride-header">
                    <div className="ride-id">Ride #{ride.id}</div>
                    <div className="requested-time">{ride.dayOfWeek} {formatTime(ride.requestedTime)}</div>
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
                      <span className="fare-label">Fare Estimate:</span>
                      <span className="fare-amount">${typeof ride.fareEstimate === 'number' ? ride.fareEstimate.toFixed(2) : 'N/A'}</span>
                    </div>
                    
                    <div className="ride-status">
                      <span className="status-label">Status:</span>
                      <span className={`status-value status-${ride.status.toLowerCase()}`}>
                        {ride.status}
                      </span>
                    </div>
                  </div>

                  <div className="ride-actions">
                    {ride.status === 'REQUESTED' && (
                      <button
                        className="btn primary"
                        onClick={() => handleAcceptRide(ride.id)}
                        disabled={acceptingRideId === ride.id}
                      >
                        {acceptingRideId === ride.id ? 'Accepting…' : 'Accept Ride'}
                      </button>
                    )}
                    
                    {ride.status === 'ACCEPTED' && (
                      <button
                        className="btn secondary"
                        onClick={() => handleBeginRide(ride.id)}
                        disabled={beginningRideId === ride.id}
                      >
                        {beginningRideId === ride.id ? 'Beginning…' : 'Begin Ride'}
                      </button>
                    )}
                    
                    {ride.status === 'ENROUTE' && (
                      <button
                        className="btn success"
                        onClick={() => handleCompleteRide(ride.id)}
                        disabled={completingRideId === ride.id}
                      >
                        {completingRideId === ride.id ? 'Completing…' : 'Complete Ride'}
                      </button>
                    )}
                  </div>
                </div>
              ))}
          </div>
        )}
      </div>
    </div>
  );
}