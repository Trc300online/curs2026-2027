import {NasaService} from "../Service/NasaService.js"

export class NasaView{

    #nasaService;

    constructor() {
        this.#nasaService = new NasaService();
    }

    pintarDates(){
        const dates = this.#nasaService.getDates();

        for (const date of dates) {
            let option = document.createElement("option");
            option.innerText = date.label;
            document.querySelector("#dates").appendChild(option);
        }
    }
}