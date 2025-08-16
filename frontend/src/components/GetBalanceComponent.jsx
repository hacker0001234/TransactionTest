import {useState} from "react";
import axios from "axios";

export default function GetBalanceComponent() {
    const [balance, setBalance] = useState("");
    const [id, setId] = useState("");

    const getBalanceById = () => {
        axios.get("http://localhost:8081/testGet", { params: {id: id}}).then(response => setBalance(response.data.balance));
    }
    return (
        <>
            <h1>balance for {id} : {balance}</h1>
            <h4>Enter ID to get balance</h4>
            <input type={"number"} onChange={(event) => setId(event.target.value)}/>
            <button onClick={getBalanceById}>Get Balance</button>
        </>
    );
}