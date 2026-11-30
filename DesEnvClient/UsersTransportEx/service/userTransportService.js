function getUsers(){

    return fetch("https://theteacher.codiblau.com/public/exercicis/other/usuaris/list")
        .then(r => r.json())
        .then((usuaris) => {
            const usuarisFiltarts = usuaris
                .map(u => clientToDoamin(u))
                .filter(function(usuari){
                    return usuari.surname1.toLowerCase().includes('h') ||
                        usuari.surname2.toLowerCase().includes('h');
                    });

            for (const uf of usuarisFiltarts) {
                fetch("https://theteacher.codiblau.com/public/exercicis/other/usuaris/transport", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/x-www-form-urlencoded"
                    },
                    body: `idtransport=${uf.transport}`
                })
                .then(r => r.json())
                .then(transport =>{
                    console.log(transport)
                })
            }
            }
            )
}

function clientToDoamin(u) {
    return new User(u.username, u.nom, u.cognom1, u.cognom2, u.transport_idtransport);
}

function getTransportById(id) {

}

