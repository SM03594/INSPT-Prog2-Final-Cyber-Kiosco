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


/*
    Copia los valores actuales del formulario de crear/modificar producto
    hacia los inputs ocultos del formulario de cambio de stock antes de enviarlo
*/
function copiarDatosProductoAStockForm(stockForm){

    const prodForm = document.getElementById("crearModifProd-form");
    
    if(prodForm) {
        const nombre = prodForm.querySelector('input[name="nombre"]');
        const descripcion = prodForm.querySelector('input[name="descripcion"]');
        const precio = prodForm.querySelector('input[name="precio"]');
        const categoria = prodForm.querySelector('input[name="categoria"]:checked');
        const marca = prodForm.querySelector('input[name="marca"]:checked');

        stockForm.querySelector('input[name="nombre"]').value = nombre ? nombre.value : "";
        stockForm.querySelector('input[name="descripcion"]').value = descripcion ? descripcion.value : "";
        stockForm.querySelector('input[name="precio"]').value = precio ? precio.value : "";
        stockForm.querySelector('input[name="categoria"]').value = categoria ? categoria.value : "";
        stockForm.querySelector('input[name="marca"]').value = marca ? marca.value : "";
    }
}

