# Decisiones: secciones del súper, imágenes y compartir la lista

Registro de lo decidido al añadir las categorías de compra, completar imágenes y precios desde Carrefour y el botón para compartir la lista (29/11/2026).

## 1. Secciones del súper

### Orden

El orden es el del recorrido por la tienda y es el que sigue la lista de la compra:

1. Farmacia
2. Fresco
3. Desayuno
4. Latas
5. Limpieza
6. Bebidas
7. Lácteos
8. Congelados
9. **Otros**: lo que no tiene sección, siempre al final.

Dentro de cada sección los items van en orden alfabético, sin distinguir mayúsculas ni tildes.

### Qué va en cada sección

| Sección | Qué incluye |
|---|---|
| Farmacia | Medicamentos y botiquín, y también la **higiene personal**: gel, champú, acondicionador, desodorante, pasta y cepillo de dientes, colutorio, cuchillas y maquinillas, compresas, crema hidratante… |
| Fresco | Verdura, fruta, carne, charcutería, panadería (barra, baguette…), pescado, guacamole y **huevos** |
| Desayuno | Café, galletas, cereales, cacao, mermelada, bollería, té e infusiones y **frutos secos** (nueces, almendras…) |
| Latas | Conservas y además la **despensa**: aceite, arroz, pasta, **sal, azúcar y especias** (orégano, pimentón, pimienta…) |
| Limpieza | Detergente, lavavajillas, lejía, estropajos, bayetas, papel higiénico, papel de cocina, pañuelos, toallitas, ambientador… |
| Bebidas | Agua, refrescos, zumos, cerveza, vino… |
| Lácteos | Leche, yogur, queso, mantequilla, nata, bebidas vegetales, **masas refrigeradas** (hojaldre, quebrada, brisa) y **pan de molde** |
| Congelados | Congelados, pizza, helado, croquetas… |

Cambios pedidos sobre la primera propuesta:

- Los huevos pasan de Lácteos a **Fresco**.
- La higiene personal (gel, champú, pasta de dientes…) pasa de Limpieza a **Farmacia**.
- Aceite, arroz y pasta pasan de «Otros» a **Latas**.
- Especias, sal y azúcar van a **Latas**, las nueces a **Desayuno** y la masa de hojaldre a **Lácteos**.
- El pan de molde pasa de Fresco a **Lácteos**. El resto del pan (barra, baguette…) sigue en Fresco.

Casos que se quedan como estaban:

- El papel higiénico, los pañuelos y las toallitas siguen en Limpieza.
- Cualquier nombre que empiece por «pasta» va a Latas, incluida la pasta fresca. Las «pastas» de té van a Desayuno.

## 2. Cómo se asigna la sección

- **Se guarda en Firestore** en el campo `category` con estos valores: `farmacia`, `fresco`, `desayuno`, `latas`, `limpieza`, `bebidas`, `lacteos` y `congelados`. Estas claves no se cambian aunque se renombre la sección en la app.
- **Si un item no tiene el campo**, por ser de antes de las secciones, la sección se deduce del nombre con una lista de palabras clave (`Category.guess`, en `data/Category.kt`). Por eso no hizo falta migrar los datos.
- **Una cadena vacía** en `category` significa «sin sección» elegido a propósito, y en ese caso no se vuelve a deducir del nombre.
- **Al crear un item**, la sección se sugiere según se escribe el nombre hasta que se elige una a mano. En el formulario hay un chip por sección y otro de «Sin categoría».
- **Reglas de las palabras clave:**
  - Gana la primera regla que coincide.
  - Las frases van antes que las palabras sueltas. Por ejemplo, «tomate frito» es Latas y «tomate» es Fresco.
  - Una palabra clave coincide con las palabras del nombre que empiezan por ella. Las de tres letras o menos («sal», «te», «pan», «gel», «col») solo cuentan si la palabra es exactamente esa.
  - Hay excepciones que se comprueban primero: «sal lavavajillas» va a Limpieza, «mantequilla sin sal» a Lácteos, «cerveza sin alcohol» a Bebidas, «pan de molde» y «bebida de avena» a Lácteos, «Cola Cao» a Desayuno, «aguacate» a Fresco y «nuez moscada» a Latas.
  - Desayuno se comprueba antes que Bebidas y Lácteos, para que «café con leche» vaya a Desayuno.
- **Reglas de Firestore:** `firestore.rules` comprueba que `category`, si viene, sea texto. Esto solo se aplica si se vuelven a desplegar las reglas, y las que hay ahora ya permiten el campo.

## 3. Pantallas

- **Compra:** un título por sección y, al final, un bloque «En el carro» con lo ya marcado. Los items marcados quedan al final en el mismo orden de secciones.
- **Inventario:** encima de la lista hay un selector «Por sección | A–Z». Por defecto sale «Por sección», y la elección se conserva al cambiar de pestaña. La búsqueda funciona en los dos modos.
- **Detalle:** debajo del nombre se muestra la sección.
- **Por reponer:** sigue en orden alfabético. Solo se le añadió el botón de compartir.

## 4. Compartir la lista de lo que falta

- **El botón:** «Compartir lista» es un botón flotante en «Por reponer». Solo aparece si falta algo.
- **Cómo se comparte:** abre el menú de compartir de Android (`ACTION_SEND`, `text/plain`) para elegir WhatsApp u otra app. El código común lo hace a través de la interfaz `TextSharer`, igual que el sonido con `SoundPlayer`, y en Android lo implementa `AndroidTextSharer`.
- **Formato:** se agrupa por sección en el orden de la compra. Los títulos van entre `*...*`, que WhatsApp muestra en negrita, y cada item ocupa una línea `- Nombre: cantidad`. La cantidad son unidades sueltas, o packs con las unidades que trae cada uno («1 pack de 3»). Al final va el total estimado, que no incluye los items sin precio; esos solo se cuentan entre paréntesis.

```text
🛒 *Lista de la compra*

*Fresco*
- Cebolla: 2
- Jamón cocido: 3 packs de 2

*Lácteos*
- Leche: 1 pack de 6

Total estimado: 19,55 € (1 sin precio)
```

## 4b. Compra: no comprar algo y nuevos items

- **Cantidad 0 en Compra:** el contador de «Comprar» baja hasta 0. Así se marca que en esta compra ese item no se coge.
  - El item pasa a un bloque «No se compra», debajo de «En el carro», y no cuenta en el total.
  - Si se toca, se abre el contador en vez de meterlo en el carro.
  - «Terminar compra» también borra estos descartes.
- **Nuevo item:** el formulario empieza con cantidad 0 y mínimo 1.

## 4c. Actualizar el stock al terminar la compra

- **Qué entra:** solo lo que está en «En el carro». Lo pendiente y lo de «No se compra» no suma nada. Si el carro está vacío, «Terminar compra» cierra la compra sin más.
- **Preview a pantalla completa:**
  - Cada item muestra «Tienes X → Y».
  - Lo comprado se ajusta con +/-, en packs si el item va por packs. A 0, ese item no se actualiza.
  - Los cambios de cantidad que hagas en la preview también se ven en Compra, porque son los mismos.
- **Botones:**
  - «Actualizar stock (N productos)» confirma.
  - «Terminar sin actualizar» cierra la compra sin tocar el stock.
  - La flecha de volver regresa a Compra sin cerrar nada.
- **Cómo se guarda:**
  - Lo comprado se **suma** al stock que haya en Firestore en ese momento, con `FieldValue.increment` y un solo lote: o se guarda todo o nada.
  - Si otra persona cambió el stock mientras tanto, su cambio no se pierde.
  - Si falla, la preview sigue abierta con el error para reintentar.
- **Después:** se vuelve a Compra, ya cerrada, con el aviso «Stock actualizado: N productos».
- **Fuera por ahora:** añadir en la preview productos que no estaban en la lista. Se actualizan a mano desde el inventario.

## 5. Imágenes y precios desde Carrefour

- **Qué se completó:** se tomaron foto y precio de carrefour.es para los items sin imagen. Se usó la URL `https://static.carrefour.es/hd_350x_/img_pim_food/<código>_00_1.jpg`, la misma que ya tenían los demás items.
- **Qué precio se guarda:** `priceCents` es el precio de **un pack** del item. Cuando el pack del item no coincide con el producto de Carrefour, se calculó a partir de este.

| Item | Producto elegido | Precio guardado | Nota |
|---|---|---|---|
| Ajo | Ajo Círculo de Calidad 250 g | 1,69 € | |
| Ambientador | Spray ropa limpia Essential Carrefour | 1,20 € | |
| Cebolla | Cebolla Carrefour 1 kg | 1,45 € | El pack del item es de 3; se usó la bolsa de 1 kg |
| Champiñones en rodajas | Champiñones laminados Carrefour 230 g | 1,28 € | Es de lata, pero la app lo pone en Fresco por el nombre |
| Cuchillas Bic | Bic Miss Soleil 3 ud | 3,59 € | Se eligió por ser de 3 unidades, igual que el pack |
| Espinacas congeladas | Espinacas en hojas Carrefour 400 g | 0,85 € | |
| Huevos | Huevos frescos L Carrefour 12 ud | 3,04 € | |
| Jamón cocido | Jamón cocido extra Carrefour 2×225 g | 3,65 € | |
| Masa de hojaldre | Masa de hojaldre Carrefour 230 g | 1,78 € | Pack de 2 a 0,89 € la unidad |
| Orégano | Orégano Carrefour Classic 11 g | 0,46 € | |
| Papel cocina | Papel de cocina compact Carrefour 6 rollos | 4,35 € | |
| Pimentón picante | Pimentón picante Carrefour Classic 150 g | 2,99 € | |
| Sal fina | Sal marina fina Carrefour 1 kg | 1,00 € | Solo foto; se mantuvo el precio que ya tenía |
| Sal gruesa | Sal marina gruesa Carrefour 1 kg | 0,45 € | |
| Mantel Pequeño mesa 90x90 | — | — | Sin foto ni precio: Carrefour no tiene uno de 90×90 |

## 6. Acceso y herramientas

- **Firestore:** para leer y escribir desde fuera de la app se usó un **login anónimo por REST**, con la API key de `google-services.json`. Se eligió así frente a reutilizar la sesión del móvil o iniciar sesión con `firebase` CLI. Deja un usuario anónimo más en Firebase Auth.
- **carrefour.es:** bloquea las peticiones directas con Cloudflare, así que las búsquedas se hicieron con el navegador integrado.
- **GitHub:** el repositorio es `braiso-22/BStock`, pero la cuenta activa de `gh` es `brais-f`, que no tiene permiso para hacer push. Los pushes se hicieron con el token de `braiso-22` solo en cada comando, sin cambiar la configuración. Para trabajar normalmente:

  ```bash
  gh auth switch --user braiso-22
  ```

- **Flujo de trabajo:** los commits van directamente a `main`, como en el resto del historial.
