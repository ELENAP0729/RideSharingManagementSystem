import { Link } from "react-router-dom";

export function DriverLandingPage() {
  return (
    <div className="flex items-center justify-center min-h-screen bg-gradient-to-br from-blue-50 to-green-50">
      <div className="bg-white rounded-2xl shadow-xl p-12 w-full max-w-md text-center">
        <h1 className="text-4xl font-extrabold mb-6 text-gray-800">
          Driver Dashboard
        </h1>
        <p className="mb-10 text-gray-600">
          Manage your schedule and ride requests easily from here.
        </p>

        <div className="flex flex-col gap-6">
          <Link
            to="/schedule"
            className="flex items-center justify-center gap-3 bg-blue-500 text-white font-semibold py-3 px-6 rounded-xl shadow hover:bg-blue-600 transition transform hover:scale-105"
          >
            <span>📅</span>
            <span>View / Edit Schedule</span>
          </Link>

          <Link
            to="/driver-request"
            className="flex items-center justify-center gap-3 bg-green-500 text-white font-semibold py-3 px-6 rounded-xl shadow hover:bg-green-600 transition transform hover:scale-105"
          >
            <span>🚗</span>
            <span>Ride Requests</span>
          </Link>
          
          <Link
            to="/driver-rides"
            className="flex items-center justify-center gap-3 bg-purple-500 text-white font-semibold py-3 px-6 rounded-xl shadow hover:bg-purple-600 transition transform hover:scale-105"
          >
            <span>📋</span>
            <span>View My Rides</span>
          </Link>
          
          <Link
            to="/wallet"
            className="flex items-center justify-center gap-3 bg-yellow-500 text-white font-semibold py-3 px-6 rounded-xl shadow hover:bg-yellow-600 transition transform hover:scale-105"
          >
            <span>💰</span>
            <span>Wallet</span>
          </Link>
        </div>
      </div>
    </div>
  );
}