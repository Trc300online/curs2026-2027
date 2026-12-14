import {Aeroport} from "../Domain/aeroport.js";

export async function getAeroport() {

    const resultatFetch = await fetch("https://theteacher.codiblau.com/public/exercicis/airports");
    const resultat = await resultatFetch.json();

    return resultat.map(a => new Aeroport(a.code, a.name, a.lat, a.lon, a.city));
    /*
    return fetch("https://theteacher.codiblau.com/public/exercicis/airports")
        .then(r => r.json())
        .then((aeroports) => {
            console.log(aeroports);
            const aeroportsFiltrats = aeroports
                .map(a => aeroportToDomain(a))
                .filter(function (aeroport) {
                    return aeroport.nom.toLowerCase().includes('palma') || /!*input user buscador*!/
                        aeroport.ciutat.toLowerCase().includes('palma');
                });
            return aeroportsFiltrats;
        })*/
}

export function cerca(aeroports, filtro) {
    return aeroports.filter(aeroport => aeroport.nom.toLowerCase().includes(filtro.toLowerCase()) ||
        aeroport.codi.toLowerCase().includes(filtro.toLowerCase()) ||
        aeroport.ciutat.toLowerCase().includes(filtro.toLowerCase()));
}