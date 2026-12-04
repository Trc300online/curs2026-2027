import {User} from "../domain/user.js";
import {Transport} from "../domain/transport.js";

export function getUsers(){

    return fetch("https://theteacher.codiblau.com/public/exercicis/other/usuaris/list")
        .then(r => r.json())
        .then((usuaris) => {
            const usuarisFiltarts = usuaris
                .map(u => clientToDomain(u, getTransportById(u.transport_idtransport)))
                .filter(function(usuari){
                    return usuari.surname1.toLowerCase().includes('h') ||
                        usuari.surname2.toLowerCase().includes('h');
                    });
            return usuarisFiltarts;
        })
}

function clientToDomain(u, t) {
    return new User(u.username, u.nom, u.cognom1, u.cognom2, u.transport = t);
}

function getTransportById(id) {
    return fetch("https://theteacher.codiblau.com/public/exercicis/other/usuaris/transport", {
        method: "POST",
        headers: {
            "Content-Type": "application/x-www-form-urlencoded"
        },
        body: `idtransport=${id}`
    })
        .then(r => r.json())
        .then(transport =>{
            return clientTransportToDomain(transport);
        })
}

function clientTransportToDomain(t) {
    return new Transport(t.id, t.name, t.url);
}