export function pintarUsuaris(usuaris) {

    console.log(usuaris);

    let table = document.createElement("table");
    table.id = "table";
    table.style.border = "1px solid black";

    let header = document.createElement("tr");
    header.id = "header";

    let usernameTH = document.createElement("th");
    usernameTH.innerText = "Username - ";

    let nameTH = document.createElement("th");
    nameTH.innerText = "name - ";

    let surname1TH = document.createElement("th");
    surname1TH.innerText = "surname1 - ";

    let surname2TH = document.createElement("th");
    surname2TH.innerText = "surname2 - ";

    let transportTH = document.createElement("th");
    transportTH.innerText = "transport";

    header.appendChild(usernameTH);
    header.appendChild(nameTH);
    header.appendChild(surname1TH);
    header.appendChild(surname2TH);
    header.appendChild(transportTH);

    table.appendChild(header);

    document.querySelector("#app").appendChild(table);

    for (const user of usuaris) {
        let tr = document.createElement("tr");
        let usernameTD = document.createElement("td");
        usernameTD.innerText = user.username;

        let nameTD = document.createElement("td");
        nameTD.innerText = user.name;

        let surname1TD = document.createElement("td");
        surname1TD.innerText = user.surname1;

        let surname2TD = document.createElement("td");
        surname2TD.innerText = user.surname2;

        let transportTD = document.createElement("td");
        transportTD.innerText = user.transport;

        tr.appendChild(usernameTD);
        tr.appendChild(nameTD);
        tr.appendChild(surname1TD);
        tr.appendChild(surname2TD);
        tr.appendChild(transportTD);

        document.querySelector("#table").appendChild(tr);

    }
}


// versio Paulo
/*
function pintarUsuaris(usuaris) {
    const app = document.getElementById("app");

    const taula = document.createElement("table");

    const capcalera = document.createElement("thead");
    const filaCapcalera = document.createElement("tr");

    const columnes = [
        "Username",
        "Nom",
        "Cognom 1",
        "Cognom 2",
        "Nom complet",
        "Inicials",
        "Transport"
    ];

    columnes.forEach(function(columna) {
        const th = document.createElement("th");
        th.textContent = columna;

        filaCapcalera.appendChild(th);
    });

    capcalera.appendChild(filaCapcalera);
    taula.appendChild(capcalera);

    const body = document.createElement("tbody");

    for (const usuari of usuaris) {
        const trFila = document.createElement("tr");

        //Username
        const tdUsername = document.createElement("td");
        tdUsername.textContent = usuari.username;
        trFila.appendChild(tdUsername);

        //Nom
        const tdNom = document.createElement("td");
        tdNom.textContent = usuari.name
        trFila.appendChild(tdNom);

        //Cognom 1
        const tdCognom1 = document.createElement("td");
        tdCognom1.textContent = usuari.surname1
        trFila.appendChild(tdCognom1);

        //Cognom 2
        const tdCognom2 = document.createElement("td");
        tdCognom2.textContent = usuari.surname2
        trFila.appendChild(tdCognom2);

        //Nom complet
        const tdNomComplet = document.createElement("td");
        tdNomComplet.textContent =
            usuari.name + " " +
            usuari.surname1 + " " +
            usuari.surname2;


        trFila.appendChild(tdNomComplet);

        //Inicials
        const tdInicials = document.createElement("td");

        /!*tdInicials.textContent =
            usuari.name.charAt(0) +
            usuari.surname1.charAt(0);


        trFila.appendChild(tdInicials);*!/

        //Transport
        const tdTransport = document.createElement("td");

        if (usuari.transport !== null) {
            tdTransport.textContent = usuari.transport;
        } else {
            tdTransport.textContent = "";
        }

        trFila.appendChild(tdTransport);
        body.appendChild(trFila);
    }

    taula.appendChild(body);
    app.appendChild(taula);
}*/
