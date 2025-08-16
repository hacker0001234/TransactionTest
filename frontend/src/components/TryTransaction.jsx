import {useState} from "react";
import axios from "axios";

export default function TryTransaction() {
    const [transferId, setTransferId] = useState(0);
    const [receiverId, setReceiver] = useState(0);
    const [amount, setAmount] = useState(0);
    const [status, setStatus] = useState("");

    const doTransaction = () => {
        axios.post("http://localhost:8081/testTransaction", {
            transferId: transferId,
            receiverId: receiverId,
            amount: amount
        }).then(res => setStatus(res.data));
    }

    return (
        <>
            <h1>Transaction status : {status}</h1>
            <div>
                <p>введите id того,в кого хотите снять деньги:</p>
                <input type={"number"} onChange={e => setTransferId(e.target.value)}/>
            </div>
            <div>
                <p>количество:</p>
                <input type={"number"} onChange={e => setAmount(e.target.value)}/>
            </div>
            <div>
                <p>введите id того,кому хотите отправить деньги:</p>
                <input type={"number"} onChange={e => setReceiver(e.target.value)}/>
            </div>
            <button onClick={doTransaction}>do transaction</button>
        </>
    )
}