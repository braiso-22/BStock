package com.braiso22.bstock.data

/**
 * Sección del súper en la que se compra un item. El orden de las constantes es el del recorrido por la tienda
 * y es el que sigue la lista de la compra. [key] es lo que se guarda en Firestore: no cambiarlo al renombrar.
 */
enum class Category(val key: String, val label: String) {
    FARMACIA("farmacia", "Farmacia"),
    FRESCO("fresco", "Fresco"),
    DESAYUNO("desayuno", "Desayuno"),
    LATAS("latas", "Latas"),
    LIMPIEZA("limpieza", "Limpieza"),
    BEBIDAS("bebidas", "Bebidas"),
    LACTEOS("lacteos", "Lácteos"),
    CONGELADOS("congelados", "Congelados"),
    ;

    companion object {
        fun fromKey(key: String?): Category? = entries.find { it.key == key }

        /**
         * Categoría más probable a partir del nombre ("Leche entera" → Lácteos), o `null` si no se reconoce.
         * Sirve para clasificar los items que aún no tienen categoría guardada y para sugerirla al crear uno.
         */
        fun guess(name: String): Category? {
            val words = name.normalizedForSearch().split(nonLetters).filter { it.isNotEmpty() }
            if (words.isEmpty()) return null
            val text = words.joinToString(" ")
            return rules.firstOrNull { (keyword, _) -> text.matchesKeyword(keyword, words) }?.second
        }

        private val nonLetters = Regex("""[^a-z0-9]+""")

        /**
         * Palabras clave en orden de prioridad: gana la primera que aparece en el nombre.
         * Las frases van antes que sus palabras sueltas ("tomate frito" es lata, "tomate" es fresco).
         * Una palabra clave casa con cualquier palabra del nombre que empiece por ella ("yogur" → "yogures").
         */
        private val rules: List<Pair<String, Category>> = buildList {
            fun add(category: Category, vararg keywords: String) = keywords.forEach { add(it to category) }

            // Excepciones: nombres que contienen palabras de otra categoría que se comprueba antes.
            add(Category.LATAS, "tomate frito", "tomate triturado", "tomate natural", "leche de coco", "aceituna")
            add(Category.LACTEOS, "pan de molde", "pan molde", "pan bimbo", "bebida de avena", "bebida avena", "bebida de soja", "bebida soja", "bebida de almendra", "bebida almendra", "bebida de arroz")
            add(Category.LIMPIEZA, "pastillas lavavajillas", "pastilla lavavajillas", "lavavajillas", "detergente", "suavizante")
            add(Category.BEBIDAS, "sin alcohol")
            add(Category.DESAYUNO, "colacao", "cola cao")
            add(Category.FRESCO, "aguacate", "atun fresco")
            add(Category.LATAS, "nuez moscada")
            add(Category.CONGELADOS, "pizza", "helado", "congelad", "croqueta", "empanadilla", "nugget", "varitas", "hielo", "lasana", "canelon")

            add(
                Category.FARMACIA,
                "paracetamol", "ibuprofeno", "aspirina", "medicamento", "pastilla", "comprimido", "jarabe", "tirita",
                "venda", "gasa", "betadine", "alcohol 96", "suero", "vitamina", "colirio", "termometro", "protector solar",
                "crema solar", "preservativo", "farmacia", "antiseptico", "omeprazol", "frenadol", "mascarilla",
                // Higiene personal
                "gel", "champu", "acondicionador", "desodorante", "pasta de dientes", "pasta dientes", "dentifrico",
                "cepillo de dientes", "cepillo dientes", "colutorio", "enjuague", "hilo dental", "jabon de manos",
                "compresa", "tampon", "cuchilla", "maquinilla", "espuma de afeitar", "crema hidratante", "sanex",
            )
            add(
                Category.LIMPIEZA,
                "detergente", "lejia", "suavizante", "friegasuelos", "lavavajillas", "fregona", "estropajo", "bayeta",
                "servilleta", "jabon", "limpia", "amoniaco", "desengrasante", "ambientador", "insecticida", "panuelo",
                "cepillo", "toallita", "quitagrasas", "vitroceramica", "wc", "basura", "papel", "fairy", "scottex",
            )
            // Desayuno antes que bebidas y lácteos: "café con leche" o "galletas de leche" son de desayuno.
            add(
                Category.DESAYUNO,
                "cafe", "capsula", "galleta", "cereal", "muesli", "granola", "avena", "cacao",
                "nesquik", "mermelada", "confitura", "magdalena", "bizcocho", "croissant", "cruasan", "tostada",
                "biscote", "pan tostado", "te", "infusion", "manzanilla", "miel", "crema de cacahuete", "nocilla", "nutella",
                "pastas", "donut", "napolitana", "sobao",
                // Frutos secos
                "nuez", "nueces", "almendra", "avellana", "pistacho", "anacardo", "frutos secos", "pasas",
            )
            add(
                Category.BEBIDAS,
                "agua", "cerveza", "vino", "refresco", "coca", "cola", "fanta", "sprite", "aquarius", "nestea", "tonica",
                "gaseosa", "sidra", "zumo", "nectar", "ron", "ginebra", "gin", "whisky", "vodka", "vermut", "cava",
                "bebida", "red bull", "monster", "kombucha", "isotonica", "tinto",
            )
            add(
                Category.LACTEOS,
                "leche", "yogur", "queso", "mantequilla", "margarina", "nata", "kefir", "batido", "natilla", "flan",
                "cuajada", "requeson", "mozzarella", "burrata", "mascarpone", "petit", "danone", "actimel",
                "skyr", "arroz con leche",
                // Masas refrigeradas
                "hojaldre", "masa quebrada", "masa brisa",
            )
            add(
                Category.LATAS,
                "lata", "conserva", "atun", "sardina", "mejillon", "berberecho", "almeja", "navaja", "caballa",
                "anchoa", "bonito", "garbanzo", "lenteja", "alubia", "fabada", "maiz", "esparrago",
                "pimiento del piquillo", "piquillo", "pate",
                // Despensa: aceite, arroz y pasta van en el mismo pasillo
                "aceite", "arroz", "pasta", "macarron", "espagueti", "spaghetti", "tallarin", "fideo", "penne",
                "tortellini", "ravioli", "cuscus", "quinoa",
                // Sal, azúcar y especias
                "sal", "azucar", "especia", "oregano", "pimenton", "pimienta", "comino", "canela", "curry", "laurel",
                "tomillo", "romero", "colorante", "azafran", "curcuma", "caldo",
            )
            add(
                Category.FRESCO,
                // Verdura
                "verdura", "tomate", "lechuga", "cebolla", "cebolleta", "patata", "zanahoria", "pimiento", "calabacin",
                "calabaza", "berenjena", "brocoli", "coliflor", "col", "repollo", "ajo", "pepino", "espinaca", "acelga",
                "champinon", "seta", "puerro", "apio", "judia", "rucula", "canonigo", "ensalada", "boniato",
                "jengibre", "perejil", "cilantro", "albahaca", "alcachofa", "remolacha", "rabano", "hortaliza",
                // Fruta
                "fruta", "platano", "banana", "manzana", "pera", "naranja", "mandarina", "limon", "lima", "uva",
                "fresa", "freson", "frambuesa", "arandano", "melon", "sandia", "kiwi", "pina", "mango", "melocoton",
                "nectarina", "ciruela", "cereza", "higo", "granada", "papaya", "paraguaya", "albaricoque",
                // Carne
                "carne", "pollo", "pechuga", "muslo", "contramuslo", "alita", "ternera", "vacuno", "cerdo", "filete",
                "hamburguesa", "salchicha", "albondiga", "costilla", "chuleta", "solomillo", "secreto", "presa",
                "cordero", "conejo", "picada", "lomo", "panceta", "pavo",
                // Charcutería
                "jamon", "chorizo", "salchichon", "fuet", "longaniza", "embutido", "bacon", "mortadela", "sobrasada",
                "cecina", "morcilla", "charcuteria", "loncha",
                // Panadería
                "pan", "barra", "baguette", "chapata", "hogaza", "panaderia",
                // Pescado
                "pescado", "salmon", "merluza", "bacalao", "dorada", "lubina", "rape", "gamba", "langostino",
                "calamar", "sepia", "pulpo", "boqueron", "lenguado", "trucha", "emperador", "marisco", "surimi",
                // Huevos
                "huevo",
                // Guacamole y similares de la zona de frescos
                "guacamole", "hummus", "gazpacho", "salmorejo",
            )
        }

        private fun String.matchesKeyword(keyword: String, words: List<String>): Boolean =
            if (' ' in keyword) {
                // Frase: tiene que aparecer tal cual empezando en una palabra.
                (" $this").contains(" $keyword")
            } else {
                // Las palabras muy cortas ("te", "gin", "col") solo casan enteras para no confundirse con otras.
                words.any { if (keyword.length <= 3) it == keyword else it.startsWith(keyword) }
            }
    }
}

/** Orden alfabético sin distinguir mayúsculas ni tildes ("Ácido" va con la "a", no al final). */
val nameComparator: Comparator<Item> = compareBy { it.name.normalizedForSearch() }

/** Orden de la compra: primero por sección del súper (lo que no tiene categoría al final) y luego por nombre. */
val shoppingComparator: Comparator<Item> =
    compareBy<Item> { it.category?.ordinal ?: Category.entries.size }.then(nameComparator)
