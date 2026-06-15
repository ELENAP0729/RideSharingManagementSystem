import {createBrowserRouter, Navigate} from "react-router-dom";
// @ts-ignore
import { LoginPage } from "../page/UserLogin.tsx";
// @ts-ignore
import { UserRegistration } from "../page/Registration.tsx";
import SchedulePage from "../SchedulePage.tsx";
import {RequestRidePage} from "../page/RiderRequest.tsx";
import {DriverRidesPage} from "../components/DriverRides.tsx";
import { DriverLandingPage } from "../driverLandingPage.tsx";
import { WalletPage } from "../page/WalletPage.tsx";
import { DriverRidesViewPage } from "../page/DriverRidesView.tsx";
import { RiderLandingPage } from "../page/RiderLandingPage.tsx";

const router = createBrowserRouter([
    {
        path: "/login",
        element: <LoginPage />
    },
    {
        path: "/register",
        element: <UserRegistration />
    },
    {
        path: "/schedule",
        element: <SchedulePage />
    },
    {
        path: "/request-ride",
        element: <RequestRidePage />
    },
    {
        path: "/driver-request",
        element: <DriverRidesPage />
    },
    {
        path: "/",
        element: <Navigate to="/login" replace />
    },
    {
        path: "/driver",
        element: <DriverLandingPage />
    },
    {
        path: "/rider",
        element: <RiderLandingPage />
    },
    {
        path: "/wallet",
        element: <WalletPage />
    },
    {
        path: "/driver-rides",
        element: <DriverRidesViewPage />
    }
]);

export default router;