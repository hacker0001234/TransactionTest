import {useState} from "react";
import axios from "axios";

export default function MainComponent(){
    const [balance, setBalance] = useState("");

    const addBalance = (event) => {
        axios.post("http://localhost:8081/testPost",{"balance": balance})
            .then();
        event.preventDefault();
        setBalance("");
    }

    return (
        <div>
            <h1>Balance: {balance}</h1>
            <input type={"number"} onChange={(e) => setBalance(e.target.value)} value={balance}/>
            <button onClick={addBalance}>add balance</button>
        </div>
    );
}