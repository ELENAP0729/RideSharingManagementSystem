import { Link } from "react-router-dom";

export function RiderLandingPage() {
  return (
    <div className="flex items-center justify-center min-h-screen bg-gradient-to-br from-blue-50 to-green-50">
      <div className="bg-white rounded-2xl shadow-xl p-12 w-full max-w-md text-center">
        <h1 className="text-4xl font-extrabold mb-6 text-gray-800">
          Rider Dashboard
        </h1>
        <p className="mb-10 text-gray-600">
          Request rides and manage your account easily from here.
        </p>

        <div className="flex flex-col gap-6">
          <Link
            to="/request-ride"
            className="flex items-center justify-center gap-3 bg-blue-500 text-white font-semibold py-3 px-6 rounded-xl shadow hover:bg-blue-600 transition transform hover:scale-105"
          >
            <span>🚕</span>
            <span>Request Ride</span>
          </Link>

          <Link
            to="/wallet"
            className="flex items-center justify-center gap-3 bg-green-500 text-white font-semibold py-3 px-6 rounded-xl shadow hover:bg-green-600 transition transform hover:scale-105"
          >
            <span>💰</span>
            <span>Wallet</span>
          </Link>
        </div>
      </div>
    </div>
  );
}