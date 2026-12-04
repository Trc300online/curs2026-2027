import {getUsers} from "../service/userTransportService.js";
import {pintarUsuaris} from "./userTransportView.js";

const usuaris = getUsers().then(usuaris=>{
    console.log("Usuaris app",usuaris);
    pintarUsuaris(usuaris);
});

