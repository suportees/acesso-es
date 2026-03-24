$( document ).ready(function() {
	/* 
	 **
	 * Todos os componentes com a classe number passam por uma verificação para ver se o valor digitado é número
	 */
	$(".number").keypress(
	    function isNumber(evt) {
	        evt = (evt) ? evt : window.event;
	        var charCode = (evt.which) ? evt.which : evt.keyCode;
	        if (charCode > 31 && (charCode < 48 || charCode > 57)) {
	            return false;
	        }
	        return true;
	    }
	);
	
	
	/**
	 * Modal de Confirmação padrão 2ºparte
	 */
	$(".ok-confirmacao").click(function () {
	    acaoConfirmado = true;
	    if (itemConfirmado) {
	        itemConfirmado[0].click();
	    } else {
	        if (classConfirmado) {
	            $("." + classConfirmado)[0].click();
	        }
	    }
			$("#confirmacao").modal('show');
	});
		
	$('input,textarea').on("change", function(){
		if (!$(this).val().replace(/\s/g, '').length) {
			$(this).val("");
		}
	});
	
	/*Impede que o usuário entre com um espaço vazio no início do input*/
	$('input,textarea').keydown(function(event){
		if($(this).val().length == 0 && event.keyCode == 32){
			return false;
		}
	});
	
/*	Impede que um campo  de textarea receba uma string de espaços vazios
	$('textarea').on("change", function(){
		if (!$(this).val().replace(/\s/g, '').length) {
			$(this).val("");
		}
	});
	
	Impede que o usuário entre com um espaço vazio no início do textarea
	$('textarea').keydown(function(event){
		if($(this).val().length == 0 && event.keyCode == 32){
			return false;
		}
	});*/
	
/*	$('textarea').keyup(function(event){
		console.log(JSON.stringify(event));
		console.log(event.keyCode);
		if($(this).val().length <= 1 && event.keyCode == 32){
			return false;
		}
	});*/
});

/**
 * Modal de confirmação ao excluir
 */
var acaoConfirmado = false;
var itemConfirmado = null;
var classConfirmado = null;

function confirm(item, titulo, texto, classe) {
    if (!acaoConfirmado) {
        if (item.toString() == "[object Object]") {
            itemConfirmado = item;
        }
        classConfirmado = classe;
        $("#titulo-confirmacao").html(titulo ? titulo : "Deseja realmente continuar?");
				if(texto) {
					$(".texto-confirmacao").html(texto);
				} else {
					$(".texto-confirmacao").hide();
				}
        $("#confirmacao").modal('show');
        return false;
    } else {
        acaoConfirmado = false;
        itemConfirmado = null;
        classConfirmado = null;
        return true;
    }
}

var formCuidado = $(".form-group.cuidado");
var cuidadoCampoInvalido = formCuidado.children('input').val();
formCuidado.closest('form').find(':submit').attr("disabled", true);
var validado = $(".form-group.cuidado").length > 0 ? true : false;

$(".validar").blur(function () {
	if (formCuidado[0] == $(this).parent()[0]) {
		if ($(this).val() != cuidadoCampoInvalido) {
			$(this).closest('form').find(':submit').attr("disabled", false);
		    validado = false;
		} else {
			formCuidado.closest('form').find(':submit').attr("disabled", true);
		    validado = true;
		}
	}
	if($(this).attr("controller"))
		validarCampo($(this), tratarResultado, validado, $(this).attr("controller"));
	else
		validarCampo($(this), tratarResultado, validado);
});

function validarCampo(campo, tratarResultado, validado, controller) {
    campo.nextAll(".validation").remove();
    if ($(".validation").length == 0 && !validado) {
        campo.closest('form').find(':submit').attr("disabled", false);
    }
    if (campo.val() != campo.prop("defaultValue")) {
        if (campo.attr("readonly") != "readonly") {
        	 var urlFinal = "";
        	if(controller)
        		urlFinal = "/pax-eventos/"+controller+"/";
            urlFinal += 'validarCampo?campo=' + campo.attr("id") + '&value=' + campo.val();
            $.ajax({
                url: urlFinal,
                context: document.body,
                success: function (data) {
                    tratarResultado(data, campo);
                }
            });
        }
    }
}

function tratarResultado(result, campo) {
    if (result == "false") {
        var nomeCampo = campo.attr("name");
        nomeCampo = campo.attr("name").substring(campo.attr("name").indexOf(".") + 1)
        addMensagemValidacao(campo, "Esse " + nomeCampo + " já existe no sistema")
    }
}

function addMensagemValidacao(campo, mensagem) {
    campo.closest('form').find(':submit').attr("disabled", true);
    campo.after("<div class='validation text-danger'>" + mensagem + "</div>");
    /* 			campo.parent().after(
    					"<div class='col-sm-2'></div><div class='validation col-sm-5'>"
    							+ mensagem + "</div>");   */
}

