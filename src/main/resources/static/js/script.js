/*
    Despliega y retrae el dropdown de opcion multiple en 
    seccion productos (osea index.hmtl) 
*/
function toggleDropdown(element){

    const container = element.closest(".drop-down-mult");
    const dropdown = container.querySelector(".dropdown");
    const flecha = container.querySelector(".flecha");

    dropdown.style.display = dropdown.style.display === "block" ? "none" : "block";
    flecha.classList.toggle("open");
}


/*
    Actualiza las opciones seleccionadas del menu de 
    opcion multiple en seccion productos (osea index.hmtl) 
*/
function updateSelected(checkbox){

    const container = checkbox.closest(".drop-down-mult");

    const checked = container.querySelectorAll(".dropdown input:checked").length;

    const text = container.querySelector(".select-box-text");
    
    const placeholder = container.dataset.placeholder;

    if(checked === 0){
        text.textContent = placeholder;
    }
    else if(checked === 1){
        text.textContent = "1 seleccionado";
    }
    else{
        text.textContent = checked + " seleccionados";
    }
}

