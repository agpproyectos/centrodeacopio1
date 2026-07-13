package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

data class CategoryInfo(
    val id: String,
    val name: String,
    val icon: ImageVector,
    val presets: List<String>
)

object CategoryPreset {
    const val MEDICAMENTOS = "Medicamentos"
    const val PANALES = "Pañales"
    const val ROPA = "Ropa"
    const val FORMULAS = "Fórmulas Infantiles"
    const val ENLATADOS = "Enlatados"
    const val JABON_HIGIENE = "Higiene y Jabón"
    const val CALZADO = "Calzado"
    const val DORMITORIO = "Colchonetas y Cobijas"
    const val OTROS = "Otros"

    val categories = listOf(
        CategoryInfo(
            id = MEDICAMENTOS,
            name = "Medicamentos y Fármacos",
            icon = Icons.Default.MedicalServices,
            presets = listOf(
                "Ibuprofeno 400mg (Analgésico / AINE)",
                "Paracetamol 500mg (Analgésico)",
                "Acetaminofén 500mg (Analgésico)",
                "Loratadina 10mg (Antialérgico / Antihistamínico)",
                "Desloratadina 5mg (Antialérgico)",
                "Pregabalina 75mg (Modulador de dolor neuropático)",
                "Pregabalina 150mg (Modulador de dolor neuropático)",
                "Losartán Potásico 50mg (Antihipertensivo)",
                "Losartán Potásico 100mg (Antihipertensivo)",
                "Enalapril Maleato 20mg (Antihipertensivo)",
                "Amlodipina 5mg (Antihipertensivo)",
                "Amlodipina 10mg (Antihipertensivo)",
                "Metformina 500mg (Antidiabético oral)",
                "Metformina 850mg (Antidiabético oral)",
                "Glibenclamida 5mg (Antidiabético oral)",
                "Insulina Humana NPH / Rápida (Vial/Lapicero)",
                "Aspirina Infantil 81mg (Antiagregante plaquetario / Anticoagulante)",
                "Clopidogrel 75mg (Antiagregante plaquetario / Anticoagulante)",
                "Omeprazol 20mg (Protector Gástrico)",
                "Atorvastatina 20mg (Cardiovascular / Colesterol)",
                "Diclofenac Sódico 50mg (Antiinflamatorio)",
                "Amoxicilina 500mg (Antibiótico)",
                "Amoxicilina Suspensión Infantil",
                "Suero Fisiológico / Rehidratación Oral",
                "Alcohol Antiséptico 70%",
                "Gasas Estériles y Vendas",
                "Multivitamínicos (Gomitas / Tabletas)"
            )
        ),
        CategoryInfo(
            id = PANALES,
            name = PANALES,
            icon = Icons.Default.BabyChangingStation,
            presets = listOf(
                "Pañales Adulto - Talla S",
                "Pañales Adulto - Talla M",
                "Pañales Adulto - Talla L",
                "Pañales Adulto - Talla XL",
                "Pañales Niño - Talla RN (Recién Nacido)",
                "Pañales Niño - Talla P (Pequeño)",
                "Pañales Niño - Talla M (Mediano)",
                "Pañales Niño - Talla G (Grande)",
                "Pañales Niño - Talla XG",
                "Pañales Niño - Talla XXG"
            )
        ),
        CategoryInfo(
            id = ROPA,
            name = ROPA,
            icon = Icons.Default.Checkroom,
            presets = listOf(
                "Ropa Deportiva - Dama (Talla S)",
                "Ropa Deportiva - Dama (Talla M)",
                "Ropa Deportiva - Dama (Talla L)",
                "Ropa Deportiva - Caballero (Talla S)",
                "Ropa Deportiva - Caballero (Talla M)",
                "Ropa Deportiva - Caballero (Talla L)",
                "Ropa Casual - Dama",
                "Ropa Casual - Caballero",
                "Ropa - Niños",
                "Ropa - Niñas",
                "Ropa de Invierno / Abrigos"
            )
        ),
        CategoryInfo(
            id = FORMULAS,
            name = "Alimentos, Leche y Fórmulas",
            icon = Icons.Default.ChildCare,
            presets = listOf(
                "Compota de Manzana (Alimento Infantil)",
                "Compota de Pera (Alimento Infantil)",
                "Compota de Durazno / Frutas mixtas",
                "Leche Completa en Polvo (Bolsa/Lata)",
                "Leche Maternizada / Fórmulas Especiales",
                "Leche Líquida Completa UHT (Litro)",
                "Jugo de Manzana / Pera / Durazno (Tetrapack)",
                "Teteros / Biberones Infantiles (Plástico libre de BPA)",
                "Galletas de Soda (Paquete / Unidad)",
                "Galletas María (Paquete / Unidad)",
                "Galletas de Avena / Integrales",
                "Fórmula Infantil - Etapa 1 (0-6 meses)",
                "Fórmula Infantil - Etapa 2 (6-12 meses)",
                "Fórmula Infantil - Etapa 3 (1-3 años)"
            )
        ),
        CategoryInfo(
            id = ENLATADOS,
            name = ENLATADOS,
            icon = Icons.Default.Kitchen,
            presets = listOf(
                "Sardinas enlatadas",
                "Atún enlatado en agua",
                "Atún enlatado en aceite",
                "Jamón endiablado / Diablitos",
                "Carne de res enlatada",
                "Pollo enlatado",
                "Granos / Caraotas enlatadas"
            )
        ),
        CategoryInfo(
            id = JABON_HIGIENE,
            name = JABON_HIGIENE,
            icon = Icons.Default.CleanHands,
            presets = listOf(
                "Jabón de baño corporal",
                "Jabón de lavar ropa (Barra / Polvo)",
                "Pasta / Crema Dental",
                "Cepillos de dientes (Adulto / Niño)",
                "Toallas Sanitarias Femeninas",
                "Papel Higiénico",
                "Champú / Shampú",
                "Desodorante"
            )
        ),
        CategoryInfo(
            id = CALZADO,
            name = CALZADO,
            icon = Icons.Default.Snowshoeing, // substitute for shoes
            presets = listOf(
                "Zapatos - Caballero",
                "Zapatos - Dama",
                "Zapatos - Niños / Niñas",
                "Sandalias / Cholas de Goma"
            )
        ),
        CategoryInfo(
            id = DORMITORIO,
            name = DORMITORIO,
            icon = Icons.Default.Bed,
            presets = listOf(
                "Colchonetas de espuma",
                "Cobijas térmicas",
                "Toallas de baño",
                "Sábanas para cama individual",
                "Sábanas para cama matrimonial",
                "Almohadas"
            )
        ),
        CategoryInfo(
            id = OTROS,
            name = OTROS,
            icon = Icons.Default.Category,
            presets = listOf(
                "Agua Mineral Embotellada (Litro)",
                "Linternas de mano",
                "Pilas / Baterías AA / AAA",
                "Platos y vasos desechables",
                "Fósforos / Encendedores",
                "Kits de Primeros Auxilios"
            )
        )
    )
}
