package br.com.supermercados.prices.basicitem;

import java.util.List;

final class HygieneItems {

    private static final String AISLE = "Higiene";

    static final List<BasicItem> ALL = List.of(
        BasicItem.of(
            "papel-higienico",
            "Papel higiênico folha dupla",
            AISLE,
            Measure.UN,
            "12",
            "^PAPEL HIG(?:IENICO)?\\b",
            "SIMPLES|TRIPLA|ROLAO|300|UMEDECIDO|LENCO|INTERFOLHA|INTERFOLHADO|TOALHA")
            .alsoKnownAs("papel", "papel higiênico"),
        BasicItem.of(
            "papel-higienico-folha-tripla",
            "Papel higiênico folha tripla",
            AISLE,
            Measure.UN,
            "12",
            "^PAPEL (?:HIGIENICO|HIG)\\b(?=.*\\b(?:TRIPLA|TRIP|FT|TRI)\\b)",
            "UMEDECIDO|LENCO|TOALHA|INTERFOLH[A-Z]*|ROLAO|300")
            .alsoKnownAs("papel higiênico"),
        BasicItem.of(
            "papel-higienico-folha-simples",
            "Papel higiênico folha simples",
            AISLE,
            Measure.UN,
            "4",
            "^PAPEL (?:HIGIENICO|HIG)\\b(?=.*\\b(?:SIMPLES|SIMP|FS)\\b)",
            "UMEDECIDO|LENCO|TOALHA|INTERFOLH[A-Z]*|ROLAO|300|300M|500M|DUPLA")
            .alsoKnownAs("papel higiênico"),
        BasicItem.of(
            "creme-dental",
            "Creme dental",
            AISLE,
            Measure.KG,
            "0.09",
            "^(?:CREME|CR|GEL|PASTA) (?:DENTAL|DENT|DENTE|DE DENTE)\\b",
            "SENSODYNE|SENSITIVE|SENSIT|SENS|SENSI|SENSIBILIDADE|WHITE|WHIT|BRANQ[A-Z]*|BRANQUEADOR|LUMINOUS"
                    + "|INFANTIL|KIDS|INF|JUNIOR|BABY|PRO ALIVIO|ELMEX|PARODONTAX|GENGIVAS?|GENG|CLINICAL|CARVAO"
                    + "|CHARCOAL|ORTHO|VEG[A-Z]*|DENTADURA|COREGA|TOM JERRY|SMILES|MINIONS|BEBE|PERIOGARD|GUM"
                    + "|BITUFO|CURAPROX|KIT|BONI|3D|TOTAL 12|TOT[A-Z]*|TOTAL|ESCOVA|SEM FLUOR|S FLUOR|NATURAL"
                    + "|NATURALS|ORGANICO|FIXADOR|PERFECT|PROTESE|ENCIAS|ORAL B|TANDY|CONDOR|NEUTRACARE"
                    + "|REPARA[A-Z]*|ALIVIO|ENZIMA[A-Z]*|MALVATRICIN|CONTENTE|SPIDER|PATRULHA|BARBIE|PRINCESA[S]?"
                    + "|ULTRA|LUM|HOT WHEELS|PERIO|STAGES|SIAGE|PETS|T12|CARMED|MINHOCAS")
            .alsoKnownAs("pasta de dente", "colgate", "creme dental"),
        BasicItem.of(
            "escova-dental",
            "Escova de dentes adulto",
            AISLE,
            Measure.UN,
            "1",
            "^(?:ESCOVA|ESC) (?:DE )?(?:DENTAL|DENT|DENTES?)\\b",
            "INFANTIL|INF|KIDS|JUNIOR|BABY|ELETRICA|PORTA|INTERDENTAL|VIAGEM|ORTODONTICA|REFIL|BEBE|PILHA|ELET"
                    + "|SENSODYNE|CURAPROX|BAMBU|ANOS|ESTOJO|DISNEY|PRINCESAS?|CARROS|CREME|BARBIE|HOT WHEELS"
                    + "|SPIDER|PATRULHA|SMILES|MINIONS|ORTHO|BATMAN|KIT|GEL|MICKEY|MINNIE|PROTESE|DENTADURA"
                    + "|LIMPADOR|DINO|TANDY|JERRY|FROZEN|POKEMON|ULTRA CLINICAL|CHUPETA|MARVEL|HOMEM")
            .alsoKnownAs("escova de dente")
            .soldByThePiece(),
        BasicItem.of(
            "fio-dental",
            "Fio dental",
            AISLE,
            Measure.M,
            "50",
            "^(?:FIO|FITA) DENTAL\\b",
            "HASTE|FLOSS PICK|FLOSSER|PALITO|SUPERFLOSS|BOLSA|KIT|PICK|CALCINHA|COM HASTE|FLOSSPICK")
            .alsoKnownAs("fita dental"),
        BasicItem.of(
            "enxaguante-bucal",
            "Enxaguante bucal",
            AISLE,
            Measure.L,
            "0.5",
            "^(?:ENXAGUANTE|ENXAG|ENX|ANTISSEPTICO|ANTISSEP|ANTIS|SOL|SOLUCAO|ANTI SEPTICO"
                    + "|ANTISEPTICO)(?: [A-Z]+){0,1} (?:BUCAL|BUC)\\b",
            "INFANTIL|KIDS|WHITE|WHITENING|PERIOGARD|CLINICAL|JUNIOR|SPRAY|SENSODYNE|INF|MALVATRICIN|REPARA"
                    + "|CLOREXIDINA|PERIOTRAT|GENGIVAS?|GENG|BABY|ORTHO|BITUFO|PERIO|CARMED")
            .alsoKnownAs("listerine", "antisséptico bucal"),
        BasicItem.of(
            "sabonete-em-barra",
            "Sabonete em barra",
            AISLE,
            Measure.KG,
            "0.085",
            "^(?:SABONETE|SABON|SABO|ST|SAB)\\b(?=.*\\b(?:[6-9][0-9](?:G|GR|GRS)|100G|1[0-3][05](?:G|GR))\\b)",
            "LIQUIDO|LIQ|INTIMO|INT|FACIAL|INFANTIL|INF|BABY|BEBE|JOHNSONS?|GRANADO|PHEBO|ENXOFRE|ACNE|ACNASE"
                    + "|ANTIBAC[A-Z]*|PROTEX|DERMA[A-Z]*|AROEIRA|GLICERINA|GLICERINADO|VEG[A-Z]*|REFIL|PO|ESPUMA"
                    + "|GEL|DOVE|NIVEA|ASEPXIA|VINOLIA|SPIDER|PUREZA|BARBATIMAO|SEBO|ARGILA|CARVAO|LEITE DE ROSAS"
                    + "|KIT|PET|CAES|[0-9]+ML|KIDS|SOAPEX|ADERMA|COCO|MARINHO|MASC|ARTESANAL|PUMPKIN|HUGGIES|POM"
                    + "|NATURA|ESFOLIANTE|LAVITAN|NEUTROGENA|CETAPHIL|CERAVE|ALMA|SULFUR|GRANAD|HIPOGLOS|BB|TURMA"
                    + "|JJ|ROGER|PIELSANA|CLOREXIDINA|LACTO")
            .alsoKnownAs("sabonete", "sabonete lux", "sabonete palmolive"),
        BasicItem.of(
            "sabonete-antibacteriano",
            "Sabonete antibacteriano em barra",
            AISLE,
            Measure.KG,
            "0.085",
            "^(?:SABONETE|SABON|ST|SAB)\\b(?=.*\\b(?:PROTEX|ANTIBAC[A-Z]*|LIFEBUOY|LIFEB|BACT[A-Z]*"
                    + "|ANTIBACT)\\b)(?=.*\\b(?:[6-9][0-9](?:G|GR)|100G|1[0-3][05](?:G|GR))\\b)",
            "LIQUIDO|LIQ|INTIMO|FACIAL|INFANTIL|BABY|REFIL|MAOS|[0-9]+ML|GEL|KIT|PET")
            .alsoKnownAs("sabonete protex"),
        BasicItem.of(
            "sabonete-liquido",
            "Sabonete líquido",
            AISLE,
            Measure.L,
            "0.25",
            "^(?:SABONETE|SABON|ST|SAB)\\b(?=.*\\b(?:LIQUIDO|LIQ|LIQUI)\\b)",
            "INTIMO|INT|FACIAL|INFANTIL|INF|BABY|BEBE|JOHNSONS?|GRANADO|PHEBO|ACNE|ACNASE|DERMA[A-Z]*|REFIL|KIDS"
                    + "|PET|ESFOLIANTE|KIT|DOVE|NIVEA|NEUTROGENA|CETAPHIL|5L|GALAO|CERAVE|LOCCITANE|HUGGIES|NATURA"
                    + "|REF|ROGER|DERMACYD|DERMAC|LUCRETIN|CHAMPAGNE|INTIMUS|ESPUMA|LOREAL|LACTACYD|ANTISSEP[A-Z]*"
                    + "|MAOS E CORPO 5|PUMP REFIL|LUBRIDERM|PROFISSIONAL|JJ|PIELSANA|VAGISIL|TURMA|MASC|POM|INTMO"
                    + "|PAMPERS|VEGANO")
            .alsoKnownAs("sabonete líquido para mãos"),
        BasicItem.of(
            "shampoo",
            "Shampoo",
            AISLE,
            Measure.L,
            "0.325",
            "^(?:SHAMPOO|SH|SHAMPO|SHAMP)\\b",
            "CONDICIONADOR|COND|CONDIC|INFANTIL|INF|KIDS|BABY|BEBE|JOHNSONS?|ANTICASPA|A CASPA|CASPA|ANTI CASPA"
                    + "|SECO|SECA|PET|CAES|CAO|CACHORRO|GATOS?|AUTOMOTIVO|AUTO|CARRO|LAVA|2X1|2 EM 1|2EM1|3X1"
                    + "|3 EM 1|MASC|MEN|MATIZADOR|REFIL|KIT|KERASTASE|WELLA|KERATIN|LOREAL PROF|1L|1 L|TINT[A-Z]*"
                    + "|MURIEL|PIOLHO|CLEAR|HEAD|H S|SELSUN|TIO NACHO|PHYTOERVAS|LOLA|INOAR|TRUSS|NAZCA|VEG[A-Z]*"
                    + "|DESAMARELADOR|JJ|CERA|VONIXX|HIDRATANTE CORPO|MAIS CONDICIONADOR|LACAN|CARE SALON|PLANCTON"
                    + "|LOREAL|ELSEVE|HERBAL|OGX|SIAGE|MAESTRO|BARBA|CREME|PROBELLE|POM|HUGGIES|TURMA|MICKEY"
                    + "|BIO EXTRATUS|GRANADO|CAVALO|HASKELL|YAMASTEROL|900ML|800ML|DOG|SANOL|PROCAO|MEDICASP")
            .alsoKnownAs("xampu"),
        BasicItem.of(
            "condicionador",
            "Condicionador",
            AISLE,
            Measure.L,
            "0.325",
            "^(?:CONDICIONADOR|CONDIC|COND)\\b(?!.*\\b(?:PIMENTA|OREGANO|COLORIFICO|PAPRICA|COMINHO|CANELA|CURRY"
                    + "|LOURO|ACAFRAO|MOSTARDA|ALHO|SABOR|KITANO|KODILAR|CHIMICHURRI|LEMON|ALECRIM|GENGIBRE|CRAVO"
                    + "|MANJERICAO|BICARB|COLORAU|SAL|SALSA|CEBOLA|BAIANO|GERGELIM|URUCUM|NOZ|ERVA|ERVAS|FRANGO"
                    + "|CARNE|CHURRASCO|MASSALA|TOMILHO|SIAMAR|MIL|TEMPERO|COENTRO|FOLHA)\\b)(?=.*\\b[0-9]+ML\\b)",
            "SHAMPOO|SH|INFANTIL|INF|KIDS|BABY|BEBE|JOHNSONS?|ANTICASPA|PET|CAES|MASC|MEN|MATIZADOR|REFIL|KIT"
                    + "|KERASTASE|WELLA|1L|1 L|TINT[A-Z]*|INOAR|LOLA|TRUSS|VEG[A-Z]*|JJ|LOREAL|ELSEVE|HERBAL|OGX"
                    + "|SIAGE|PROBELLE|3 MINUTOS|3 MIN|3MM|3M|MILAGROSO|3MINUTOS|AMPOLA|PRE|BIO EXTRATUS|GRANADO"
                    + "|HASKELL|900ML|800ML|170ML|AR|TURMA|POM|HUGGIES|LEAVE|150ML|DOG|SANOL|PROCAO|RINALDI")
            .alsoKnownAs("creme rinse"),
        BasicItem.of(
            "creme-para-pentear",
            "Creme para pentear",
            AISLE,
            Measure.L,
            "0.3",
            "^(?:CREME|CR|CREM)(?: (?:PARA|P|DE))? (?:PENTEAR|PENT|PENTE)\\b",
            "INFANTIL|INF|KIDS|BABY|1KG|1L|REFIL|KIT|ELSEVE|LOREAL|INOAR|LOLA|JOHNSONS?|VEG[A-Z]*|TURMA|POM|SPRAY"
                    + "|OGX|[6-9][0-9]{2}(?:ML|G)|1")
            .alsoKnownAs("creme de pentear"),
        BasicItem.of(
            "desodorante-aerossol",
            "Desodorante aerossol",
            AISLE,
            Measure.L,
            "0.15",
            "^(?:DESODORANTE|DES|DESOD|DESOD ANT|ANTITRANSPIRANTE)\\b(?=.*\\b(?:AEROSOL|AEROSSOL|AERO|AER|AEROS"
                    + "|150ML|200ML)\\b)(?!.*\\b(?:SANITARIO|SANIT|AMBIENTE|AR|LAVANDERIA)\\b)",
            "ROLL|ROLLON|ROLL ON|CREME|CR|BASTAO|STICK|CLINICAL|PES|PE|JATO SECO PES|SPRAY SQUEEZE|SQUEEZE|REFIL"
                    + "|INTIMO|TENYS|KIT|BARUEL|SPLASH|BODY|COLONIA|PO|90ML|50ML|ODORIZADOR|AXE BODY|BOM AR|GLADE"
                    + "|TALCO|DOVE CLINICAL|ANTISSEPTICO|60ML|100ML|GEL|CORPORAL|PUMP")
            .alsoKnownAs("desodorante", "rexona aerosol"),
        BasicItem.of(
            "desodorante-roll-on",
            "Desodorante roll-on",
            AISLE,
            Measure.L,
            "0.05",
            "^(?:DESODORANTE|DES|DESOD|ANTITRANSPIRANTE)\\b(?=.*\\b(?:ROLL|ROLLON|ROLON|ROL ON)\\b)",
            "CLINICAL|AEROSOL|AEROSSOL|AERO|KIT|INFANTIL|CREME|BASTAO|CRISTAL|VEG[A-Z]*")
            .alsoKnownAs("desodorante", "desodorante rolon"),
        BasicItem.of(
            "absorvente-com-abas",
            "Absorvente com abas",
            AISLE,
            Measure.UN,
            "8",
            "^(?:ABSORVENTE|ABS|ABSORV)\\b(?=.*\\b(?:ABAS?|C ABAS?|C ABA|C A|CA)\\b)",
            "DIARIO|PROTETOR|INTERNO|NOTURNO|NOT|NOTURN|NOITE|NOITES|SEIOS?|SEM ABAS?|S ABAS?|S ABA|GERIATRICO"
                    + "|TAMPAX|OB|CALCINHA|ADAPT|URINARIO|POS PARTO|PLENITUD|MAMILO|PERDA|TEEN|TENA|PANTS"
                    + "|INCONTINENCIA|SUPER NOTURNO")
            .alsoKnownAs("absorvente", "absorvente diurno"),
        BasicItem.of(
            "absorvente-noturno",
            "Absorvente noturno",
            AISLE,
            Measure.UN,
            "8",
            "^(?:ABSORVENTE|ABS|ABSORV)\\b(?=.*\\b(?:NOTURNO|NOT|NOTURN|NOITE|NOITES|NOTUR)\\b)",
            "INTERNO|SEIOS?|GERIATRICO|TAMPAX|OB|CALCINHA|URINARIO|POS PARTO|PLENITUD|TENA|PANTS|INCONTINENCIA"
                    + "|SHORT")
            .alsoKnownAs("absorvente"),
        BasicItem.of(
            "protetor-diario",
            "Protetor diário",
            AISLE,
            Measure.UN,
            "15",
            "^(?:PROTETOR|PROT|ABS|ABSORVENTE|ABSORV)\\b(?: [A-Z]+){0,2} (?:DIARIO|DIA|DIAR|DIARIOS|DIARIA)\\b",
            "SOLAR|FACIAL|ABAS|SEIOS?|NOTURNO|GERIATRICO|CHUVA|LABIAL|INTERNO|FPS|PLENITUD|TENA|URINARIO")
            .alsoKnownAs("carefree", "protetor íntimo"),
        BasicItem.of(
            "hastes-flexiveis",
            "Hastes flexíveis",
            AISLE,
            Measure.UN,
            "75",
            "^(?:HASTES?|COTONETES?|HAST|COTONET)\\b(?=.*\\b(?:FLEXIVEL|FLEXIVEIS|FLEX|FLE|JOHNSONS?|COTONETES?"
                    + "|ALGODAO|TOPZ|THEOTO|FLEXIV|HIGIE|J J|JOHNSON)\\b)",
            "BABY|BEBE|SEGURANCA|CALCINHA|INFANTIL|MAKE|MAQUIAGEM|PONTA|BABYLIMP")
            .alsoKnownAs("cotonete", "cotonetes"),
        BasicItem.of(
            "algodao",
            "Algodão",
            AISLE,
            Measure.KG,
            "0.05",
            "^ALGODAO\\b",
            "DOCE|DISCOS?|DISCO|TECIDO|HASTE|COTONETE|QUADRADO|REMOVEDOR|ROUPA|CORDAO|SABONETE|AMACIANTE"
                    + "|MAQUIAGEM|SACHE|DISC|QUAD|PROAUTO|POLIMENTO")
            .alsoKnownAs("algodão hidrófilo", "algodão em bola"),
        BasicItem.of(
            "aparelho-de-barbear",
            "Aparelho de barbear descartável",
            AISLE,
            Measure.UN,
            "2",
            "^(?:APARELHO|APAR|APARELHOS|BARBEADOR|AP)\\b(?=.*\\b(?:BARBEAR|BARB|PRESTOBARBA|BARBEADOR|BARBE"
                    + "|PROBAK|GILLETTE|BIC|GIL|GILLET)\\b)",
            "MACH ?3?|MACH3|CARGA|REFIL|VENUS|FUSION|ELETRICO|SUPORTE|MACH|SENSOR|RECARREGAVEL|KIT|SKINGUARD|LABS"
                    + "|DEPILAR|DEPIL|FEMININO|FEM|SOLEIL|LADY|SIMPLY|PROGLIDE|RECARGA|3 LAMINAS|ELASTICO|XCEL|BODY"
                    + "|FLEX ?[345]|FLEX|CORPO|HYBRID|MULHER|INTUITION|3LAM")
            .alsoKnownAs("gilete", "gillette", "prestobarba", "barbeador"),
        BasicItem.of(
            "hidratante-corporal",
            "Hidratante corporal",
            AISLE,
            Measure.L,
            "0.2",
            "^(?:HIDRATANTE|HIDRAT|LOCAO|LOCAO HID|LEITE|HID|LOC|LOCAO HIDR)\\b(?=.*\\b(?:CORPORAL|CORP|CORPO"
                    + "|MONANGE|PAIXAO|HIDRATANTE|HIDRAT|HID)\\b)(?=.*\\b(?:[234][0-9]{2}(?:ML|G|GR))\\b)",
            "FACIAL|LABIAL|MAOS|PES|INFANTIL|BABY|BEBE|JOHNSONS?|NIVEA|DOVE|NEUTROGENA|CERAVE|CETAPHIL|VASENOL"
                    + "|REFIL|SOLAR|FPS|POS SOL|OLEO|SABONETE|CABELO|CAPILAR|GEL|KIT|FIRMADOR|BEPANTOL|LUBRIDERM"
                    + "|EUCERIN|HIDRAMAIS UREIA|UREIA|GRANADO|ESFOLIANTE|LOREAL|GARNIER|TONICA|TURMA|COLONIA"
                    + "|AUTOBRONZEADOR|LIMPEZA|BARBA|VEG[A-Z]*|VICTORIA|BODY SPLASH|NATURA|OCEANE|PROBELLE"
                    + "|REPELENTE|JERGENS|GOICOECHEA|PAMPERS|HASKELL")
            .alsoKnownAs("creme hidratante", "hidratante", "monange"));

    private HygieneItems() {}
}
