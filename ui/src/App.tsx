import {RouterProvider} from "react-router-dom";
import router from "./router";

import './styles.css';


export default function App() {
  console.log("logging test");
    return (
        <div className="app-container">
            <RouterProvider router={router} />
        </div>
    );
}

