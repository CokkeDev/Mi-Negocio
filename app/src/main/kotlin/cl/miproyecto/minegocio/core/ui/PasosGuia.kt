package cl.miproyecto.minegocio.core.ui

import cl.miproyecto.minegocio.core.ui.Avance.APARECE
import cl.miproyecto.minegocio.core.ui.Avance.TOCAR
import cl.miproyecto.minegocio.core.ui.ObjetivoGuia.*

// Los pasos de la guía, en orden. El usuario crea un producto y un lote DE PRÁCTICA (se borran
// al terminar o saltar la guía, ver Navigation.kt); la venta, los gastos y los reportes solo se muestran.
val PASOS_GUIA = listOf(
    PasoGuia(
        null,
        "¡Bienvenido a Mi Negocio!",
        "Te voy a mostrar cómo usar la app sobre las pantallas reales. Vas a crear un producto y un lote " +
            "de práctica, y conocer cada sección. Al terminar se borran, así tu tienda parte limpia. " +
            "Puedes saltar la guía cuando quieras.",
    ),
    PasoGuia(AGREGAR_PRODUCTO, "Agrega un producto de práctica", "Toca “Agregar producto”. Cada producto se crea una sola vez.", TOCAR),
    PasoGuia(NOMBRE_PRODUCTO, "Escribe el nombre", "Por ejemplo: Leche entera 1L. Cuando lo escribas, toca Siguiente.", usable = true),
    PasoGuia(
        ESCANEAR_PRODUCTO,
        "Código de barras (opcional)",
        "Con “Escanear” lees el código con la cámara. Así después lo vendes con solo escanearlo.",
    ),
    PasoGuia(PRECIO_PRODUCTO, "Precio de venta", "Escribe a cuánto lo vendes, en pesos. Luego toca Siguiente.", usable = true),
    PasoGuia(GUARDAR_PRODUCTO, "Guarda el producto", "Toca “Agregar”. Si falta algo, toca Atrás y corrígelo.", APARECE),
    PasoGuia(
        INGRESAR_LOTE,
        "Ingresa un lote",
        "Un lote es una compra: cuántas unidades trajiste y cuánto pagaste. Toca “Ingresar lote”.",
        TOCAR,
    ),
    PasoGuia(COSTO_LOTE, "¿Cuánto pagaste?", "Escribe el costo total de todo el lote. La app calcula el costo por unidad.", usable = true),
    PasoGuia(UNIDADES_LOTE, "¿Cuántas unidades?", "Ajústalas con − y +, o escribe el número.", usable = true),
    PasoGuia(
        VENCIMIENTO_LOTE,
        "Vencimiento",
        "Elige la fecha, o marca “Este producto no vence”. Al vender se usa primero el lote que vence antes.",
        usable = true,
    ),
    PasoGuia(GUARDAR_LOTE, "Guarda el lote", "Toca “Guardar lote”. Si falta algo, toca Atrás y corrígelo.", APARECE),
    PasoGuia(
        MERMA,
        "Merma",
        "Si algo se vence, se daña o se pierde, regístralo aquí. Se descuenta del stock y de la ganancia.",
    ),
    PasoGuia(VOLVER_DETALLE, "Vuelve a Inicio", "Toca la flecha para volver.", TOCAR),
    PasoGuia(TAB_VENDER, "Vender", "Toca “Vender” para ver cómo se hace una venta.", TOCAR),
    PasoGuia(
        SIN_CODIGO,
        "Agrega los productos",
        "Apunta la cámara al código de barras. Si el producto no tiene código, toca “Sin código” y elígelo de la lista.",
    ),
    PasoGuia(
        TOTAL_VENTA,
        "Total y confirmar",
        "Aquí ves el total. Con “Aceptar venta” se guarda y el stock se descuenta solo.",
    ),
    PasoGuia(CERRAR_VENTA, "Sal de la venta", "Por ahora no vendas nada. Toca la X para cerrar.", TOCAR),
    PasoGuia(TAB_GASTOS, "Gastos", "Toca “Gastos”.", TOCAR),
    PasoGuia(
        AGREGAR_GASTO,
        "Anota tus gastos",
        "Luz, arriendo, transporte, bolsas… Anótalos con “Agregar gasto” para saber tu ganancia real.",
    ),
    PasoGuia(TAB_REPORTES, "Reportes", "Toca “Reportes”.", TOCAR),
    PasoGuia(
        GANANCIA_REPORTES,
        "Tu ganancia real",
        "Ventas menos compras de lotes menos gastos. Elige semana, mes o año. Más abajo está el gráfico por mes.",
    ),
    PasoGuia(TAB_INICIO, "Vuelve a Inicio", "Toca “Inicio”.", TOCAR),
    PasoGuia(MODO, "Modo día y noche", "Con el sol y la luna cambias los colores. De noche cansa menos la vista."),
    PasoGuia(
        AJUSTES,
        "Configuración",
        "Aquí creas respaldos de tus datos, ajustas los avisos de vencimiento y stock bajo, y puedes volver a ver esta guía.",
    ),
    PasoGuia(
        null,
        "¡Listo!",
        "Ya sabes lo básico. Al tocar Terminar se borra lo que creaste de práctica y la app queda lista para " +
            "tu tienda. Crea un respaldo seguido: sin él, si borras la app o cambias de teléfono, se pierden tus datos.",
    ),
)
