import Button from "./Button";
import { useState } from "react";

export default function LoginPage() {
    const [userName, setUserName] = useState("");
    const [password, setPassword] = useState("");
    function loginAction(){
                alert (`The username for this is ${userName} and the password is ${password}`)
            }
    return(
        <div>
            <label>Username </label>
            <input type="text"  onChange={e => setUserName(e.target.value)}></input><br/>
            <label>Password </label>
            <input type="password"  onChange={e => setPassword(e.target.value)}></input>
            <div>
                <Button buttonLabel="Login" action={loginAction}/>
            </div>
            
        </div>
    )
}