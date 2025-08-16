import './App.css'
import {BrowserRouter, Route, Routes} from "react-router-dom";
import MainComponent from "./components/MainComponent.jsx";
import GetBalanceComponent from "./components/GetBalanceComponent.jsx";
import TryTransaction from "./components/TryTransaction.jsx";

function App() {


  return (
    <BrowserRouter>
        <Routes>
            <Route element={<MainComponent/>} path={"/"}/>
            <Route element={<GetBalanceComponent/>} path={"/get"}/>
            <Route element={<TryTransaction/>} path={"/try"}/>
        </Routes>
    </BrowserRouter>
  )
}

export default App
