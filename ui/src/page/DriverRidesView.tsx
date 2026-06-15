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
  requestedTime: string;
}

interface Ride {
  id: number;
  pickupLocation: number;
  destination: number;
  fareEstimate: number;
  requestedTime: string;
  status: RideStatus;
  riderEmail: string;
}

const rideStatusMap: Record<number, RideStatus> = {
  0: 'REQUESTED',
  1: 'ACCEPTED',
  2: 'ENROUTE',
  3: 'COMPLETED',
  4: 'CANCELLED',
};

export function DriverRidesViewPage() {
    const [rides, setRides] = useState<Ride[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [filter, setFilter] = useState<'all' | 'active' | 'completed'>('all');

    const fetchRides = async () => {
        try {
            setLoading(true);
            setError(null);

            const data: BackendRide[] = await apiClientObject.doCall('/driver/ride/view/accepted', 'GET');
            console.log(`rides: ${data}`)
            
            const mappedRides: Ride[] = data.map(r => ({
                id: r.id,
                riderEmail: r.riderEmail,
                pickupLocation: r.pickupLocation,
                destination: r.dropOffLocation,
                fareEstimate: r.fare,
                requestedTime: r.requestedTime,
                status: rideStatusMap[r.rideStatus] || 'REQUESTED',
            }));

            console.log(`mapped rides: ${mappedRides}`)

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

    const formatTime = (iso: string) =>
        new Date(iso).toLocaleString('en-US', {
        hour: '2-digit',
        minute: '2-digit',
        });

    const filteredRides = rides.filter(ride => {
        if (filter === 'active') {
            return ride.status !== 'COMPLETED' && ride.status !== 'CANCELLED';
        }
        if (filter === 'completed') {
            return ride.status === 'COMPLETED' || ride.status === 'CANCELLED';
        }
        return true;
    });

    if (loading) {
        return (
            <div className="container">
                <div className="card">
                    <h1>My Rides</h1>
                    <p>Loading rides...</p>
                </div>
            </div>
        );
    }

    return (
        <div className="container">
            <div className="card">
                <div className="header-actions">
                    <h1>My Rides</h1>
                    <button 
                        className="btn secondary small"
                        onClick={fetchRides}
                    >
                        Refresh
                    </button>
                </div>
                
                {error && <div className="alert error">❌ {error}</div>}
                
                <div className="filter-section">
                    <div className="filter-buttons">
                        <button 
                            className={`btn ${filter === 'all' ? 'primary' : 'ghost'}`}
                            onClick={() => setFilter('all')}
                        >
                            All Rides
                        </button>
                        <button 
                            className={`btn ${filter === 'active' ? 'primary' : 'ghost'}`}
                            onClick={() => setFilter('active')}
                        >
                            Active
                        </button>
                        <button 
                            className={`btn ${filter === 'completed' ? 'primary' : 'ghost'}`}
                            onClick={() => setFilter('completed')}
                        >
                            Completed
                        </button>
                    </div>
                </div>
                
                {filteredRides.length === 0 ? (
                    <div className="alert info" style={{ textAlign: 'center', padding: '24px' }}>
                        <h3>📭 No Rides Found</h3>
                        <p>
                            {filter === 'all' 
                                ? 'You have not driven any rides yet.' 
                                : filter === 'active' 
                                    ? 'You have no active rides at the moment.' 
                                    : 'You have no completed rides yet.'}
                        </p>
                    </div>
                ) : (
                    <div className="rides-list">
                        {filteredRides.map(ride => (
                            <div key={ride.id} className="ride-card">
                                <div className="ride-header">
                                    <div className="ride-id">Ride #{ride.id}</div>
                                    <div className="requested-time">{ride.dayOfWeek} {ride.requestedTime}</div>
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
                                        <span className="fare-amount"> ${typeof ride.fareEstimate === 'number' ? ride.fareEstimate.toFixed(2) : 'N/A'}</span>
                                    </div>
                                    
                                    <div className="rider-info">
                                        <span className="rider-label">Rider:</span>
                                        <span className="rider-email">{ride.riderEmail}</span>
                                    </div>
                                    
                                    <div className="ride-status">
                                        <span className="status-label">Status:</span>
                                        <span className={`status-value status-${ride.status.toLowerCase()}`}>
                                            {ride.status}
                                        </span>
                                    </div>
                                </div>
                            </div>
                        ))}
                    </div>
                )}
            </div>
        </div>
    );
}