import {getAeroport, cerca} from "../Service/aeroportService.js";

(async () => {
    /*getAeroport().then((r) => {
        console.log(r);
    });*/
    const aeroports = await getAeroport();
    pintarInput(aeroports);
})()

function pintarInput(aeroports) {
    const input = document.createElement("input");
    input.addEventListener("input", function (){

        const aeroportsFiltrats = cerca(aeroports, this.value);
        pintarAeroports(aeroportsFiltrats);
    })

    const lable = document.createElement("label");
    lable.innerText = "cercador";

    document.body.querySelector("#app").appendChild(lable);
    document.body.querySelector("#app").appendChild(input);
}

export function pintarAeroports(aeroports) {

    if (document.querySelector("#table")) {
        document.querySelector("#table").remove();
    }

    let table = document.createElement("table");
    table.id = "table";
    table.style.border = "1px solid black";

    let header = document.createElement("tr");
    header.id = "header";

    let codeTH = document.createElement("th");
    codeTH.innerText = "Code - ";

    let nameTH = document.createElement("th");
    nameTH.innerText = "name - ";

    let latitudeTH = document.createElement("th");
    latitudeTH.innerText = "latitude - ";

    let longitudTH = document.createElement("th");
    longitudTH.innerText = "longitud - ";

    let cityTH = document.createElement("th");
    cityTH.innerText = "city";

    header.appendChild(codeTH);
    header.appendChild(nameTH);
    header.appendChild(latitudeTH);
    header.appendChild(longitudTH);
    header.appendChild(cityTH);

    table.appendChild(header);

    document.querySelector("#app").appendChild(table);

    for (const a of aeroports) {
        let tr = document.createElement("tr");
        let usernameTD = document.createElement("td");
        usernameTD.innerText = a.codi;

        let nameTD = document.createElement("td");
        nameTD.innerText = a.nom;

        let surname1TD = document.createElement("td");
        surname1TD.innerText = a.latitud;

        let surname2TD = document.createElement("td");
        surname2TD.innerText = a.longitud;

        let transportTD = document.createElement("td");
        transportTD.innerText = a.ciutat;

        tr.appendChild(usernameTD);
        tr.appendChild(nameTD);
        tr.appendChild(surname1TD);
        tr.appendChild(surname2TD);
        tr.appendChild(transportTD);

        document.querySelector("#table").appendChild(tr);

    }
}