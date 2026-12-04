import {x as xb} from "./b.js"; // as xb --> alias in case more than one export/import with the same name

const y = xb + 1;

console.log(y);