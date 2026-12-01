package br.com.supermercados.prices.basicitem;

import static br.com.supermercados.prices.basicitem.SharedExclusions.READY_MEALS;

import java.util.List;

final class ProduceItems {

    private static final String AISLE = "Hortifrúti";

    static final List<BasicItem> ALL = List.of(
        BasicItem.of(
            "tomate",
            "Tomate",
            AISLE,
            Measure.KG,
            "1",
            "^(?:TOMATE|[0-9]TOMATE)\\b",
            "MOLHO|EXTRATO|PELADO|SECO|CEREJA|GRAPE|SWEET|SUCO|POLPA|PASSATA|KETCHUP|CATCHUP|PURE|ORGANICO"
                    + "|DESIDRATADO|CONSERVA|SARDINHA|PELADOS|PEL|PELATI|TRITURADO|COQUETEL|UVA|TOMATINHO|" + READY_MEALS)
            .alsoKnownAs("tomate salada", "tomate para salada"),
        BasicItem.of(
            "batata",
            "Batata inglesa",
            AISLE,
            Measure.KG,
            "1",
            "^(?:BATATA|[0-9]BATATA)\\b",
            "DOCE|BAROA|YACON|PALHA|CHIPS|FRITA|PRE FRITA|CONGELAD[OA]|PURE|RUFFLES|PRINGLES|LAYS|ONDULADA"
                    + "|PALITO|SMILE|NOISETTE|RUSTICA|CRINKLE|ROSTI|ASTERIX|BOLINHA|ORGANICA|CONG|MCCAIN|MC CAIN"
                    + "|BEM BRASIL|PRE|CONSERVA|PROCESSADA|YOKITOS|SALSA|CALABRESA|KARITOS|JOHNNY|JACKER|CRISPS|OND"
                    + "|ONDUL|PIRAQUE|PRAMESA|SENSACOES|YAKON|FRIES|UAI|PIFPAF|BOBS|AIRFRYER|CUBOS|CANOA|CLASSICAS"
                    + "|CASA DE MAE|LISA|KERUS|" + READY_MEALS)
            .alsoKnownAs("batata inglesa", "batata lavada"),
        BasicItem.of(
            "cebola",
            "Cebola",
            AISLE,
            Measure.KG,
            "1",
            "^(?:CEBOLA|[0-9]CEBOLA)\\b",
            "ROXA|CREME|FRITA|DESIDRATADA|FLOCOS|EM PO|PO|CONSERVA|CEBOLINHA|ORGANICA|BRANCA|CARAMELIZADA"
                    + "|GRANULADA|ALHO|SALSA|CRISPY|PALHA|PICADA|ONION|" + READY_MEALS)
            .alsoKnownAs("cebola branca", "cebola amarela"),
        BasicItem.of(
            "banana-prata",
            "Banana prata",
            AISLE,
            Measure.KG,
            "1",
            "^(?:BANANA|[0-9]BANANA)\\b(?: [A-Z0-9]+){0,1} PRATA\\b",
            "CHIPS|PASSA|DESIDRATADA|ORGANICA|" + READY_MEALS)
            .alsoKnownAs("banana"),
        BasicItem.of(
            "banana-nanica",
            "Banana nanica",
            AISLE,
            Measure.KG,
            "1",
            "^(?:BANANA|[0-9]BANANA)\\b(?: [A-Z0-9]+){0,1} (?:NANICA|D AGUA|DAGUA|DA AGUA|CATURRA)\\b",
            "CHIPS|PASSA|DESIDRATADA|ORGANICA|" + READY_MEALS)
            .alsoKnownAs("banana", "banana d'água", "banana caturra"),
        BasicItem.of(
            "cenoura",
            "Cenoura",
            AISLE,
            Measure.KG,
            "1",
            "^[0-9]?CENOURA\\b",
            "BABY|RALADA|ORGANICA|ORG|CONGELADA|PICADA|CUBOS|MINI|CONSERVA|BOLO|PROCESSADA|HIGIENIZADA|FATIADA"
                    + "|PALITO|MACO|DESIDRATADA|SNACK|TIRINHAS|CHUCHU|PROCESSADO|BETERRABA|RODELA|VAGEM|BATATA"
                    + "|CUBINHO|PRE|HIGIENIZADAV|" + READY_MEALS),
        BasicItem.of(
            "beterraba",
            "Beterraba",
            AISLE,
            Measure.KG,
            "1",
            "^[0-9]?BETERRABA\\b",
            "RALADA|ORGANICA|ORG|CONGELADA|PICADA|CUBOS|CONSERVA|PROCESSADA|HIGIENIZADA|MACO|COZIDA|VACUO|PO"
                    + "|FUGINI|SALADA|RAL|" + READY_MEALS),
        BasicItem.of(
            "batata-doce",
            "Batata-doce",
            AISLE,
            Measure.KG,
            "1",
            "^[0-9]?BATATA DOCE\\b",
            "PALITO|ORGANICA|ORG|CONGELADA|CONG|PALHA|PALITOS|PRE|CUBOS|PROCESSADA|COZIDA|VACUO|FRITA|RUSTICA"
                    + "|YOKI|PO|RODELA|" + READY_MEALS)
            .alsoKnownAs("batata doce"),
        BasicItem.of(
            "batata-baroa",
            "Batata-baroa (mandioquinha)",
            AISLE,
            Measure.KG,
            "1",
            "^(?:BATATA|BAT) (?:BAROA|SALSA)\\b|^MANDIOQUINHA\\b|^BAROA\\b",
            "ORGANICA|ORG|CONGELADA|PURE|CUBOS|PROCESSADA|PALHA|CREME|PICADA|CUBO|" + READY_MEALS)
            .alsoKnownAs("mandioquinha", "batata salsa", "batata baroa"),
        BasicItem.of(
            "mandioca",
            "Aipim (mandioca)",
            AISLE,
            Measure.KG,
            "1",
            "^(?:AIPIM|MANDIOCA|MACAXEIRA)\\b",
            "FARINHA|CONGELAD[AO]|CONG|PALITO|FRITA|TOLETE CONG|PRE|POLVILHO|BOLO|CHIPS|ORGANIC[AO]|PURE|CREME"
                    + "|PUBA|MASSA|TEMPER[A-Z]*|PROCESSAD[AO]|GOMA|VACUO|PALHA|PIF|FRUTIFIQUE|SUPERGELADA|EASYCHEF|"
                    + READY_MEALS)
            .alsoKnownAs("mandioca", "macaxeira", "aipim"),
        BasicItem.of(
            "inhame",
            "Inhame",
            AISLE,
            Measure.KG,
            "1",
            "^INHAME\\b",
            "CONGELADO|ORGANICO|ORG|PURE|CHIPS|CREME|PO|PROCESSADO|" + READY_MEALS),
        BasicItem.of(
            "chuchu",
            "Chuchu",
            AISLE,
            Measure.KG,
            "1",
            "^CHUCHU\\b",
            "ORGANICO|ORG|PICADO|PROCESSADO|CUBOS|CONGELADO|" + READY_MEALS),
        BasicItem.of(
            "abobrinha",
            "Abobrinha",
            AISLE,
            Measure.KG,
            "1",
            "^(?:ABOBRINHA|ABOBORA ITALIANA)\\b",
            "ORGANICA|ORG|PICADA|PROCESSADA|ESPAGUETE|SPAGHETTI|RALADA|CONGELADA|CUBOS|FATIADA|RODELA|LASANHA"
                    + "|MINI|GRELHADA|LEGURME|TOMATE|" + READY_MEALS)
            .alsoKnownAs("abobrinha italiana", "abobrinha verde"),
        BasicItem.of(
            "abobora",
            "Abóbora cabotiá",
            AISLE,
            Measure.KG,
            "1",
            "^(?:ABOBORA|ABOB|MORANGA)\\b(?=.*\\b(?:JAPONESA|JAP|CABOTIA|CABOTIAN|KABOTIA|CABUTIA|KABOTIAN"
                    + "|CABOCHA|HOKAIDO)\\b)|^(?:CABOTIA|MORANGA)\\b",
            "PICADA|CUBOS|PROCESSADA|DESCASCADA|ORGANICA|ORG|CONGELADA|DOCE|PURE|SEMENTE|CUBO|MINI|" + READY_MEALS)
            .alsoKnownAs("abóbora", "moranga", "cabotiá", "abóbora japonesa"),
        BasicItem.of(
            "pepino",
            "Pepino",
            AISLE,
            Measure.KG,
            "1",
            "^PEPINO\\b",
            "CONSERVA|JAPONES|JAP|AGRIDOCE|ORGANICO|ORG|VIDRO|PICLES|VINAGRE|FATIADO|HEMMER|AZEDO|DILL|CAIXINHA"
                    + "|MINI|RODELAS|[0-9]+(?:G|GR)|CORNICHON|PEPINILLO|POUCH|" + READY_MEALS)
            .alsoKnownAs("pepino comum", "pepino caipira"),
        BasicItem.of(
            "pimentao-verde",
            "Pimentão verde",
            AISLE,
            Measure.KG,
            "1",
            "^PIMENTAO\\b(?=.*\\b(?:VERDE|VDE)\\b)",
            "AMARELO|VERMELHO|ORGANICO|ORG|PICADO|PROCESSADO|TRIO|COLORIDO|CONSERVA|FATIADO|" + READY_MEALS)
            .alsoKnownAs("pimentão"),
        BasicItem.of(
            "berinjela",
            "Berinjela",
            AISLE,
            Measure.KG,
            "1",
            "^(?:BERINJELA|BERINGELA)\\b",
            "CONSERVA|ORGANICA|ORG|JAPONESA|LASANHA|ANTEPASTO|PASTA|PICADA|CONGELADA|FATIADA|ANTIPASTO|CAPONATA"
                    + "|MINI|ROLINHO|[0-9]+(?:G|GR)|" + READY_MEALS),
        BasicItem.of(
            "quiabo",
            "Quiabo",
            AISLE,
            Measure.KG,
            "1",
            "^QUIABO\\b",
            "CONGELADO|CONG|ORGANICO|ORG|PICADO|CONSERVA|" + READY_MEALS),
        BasicItem.of(
            "jilo",
            "Jiló",
            AISLE,
            Measure.KG,
            "1",
            "^JILO\\b",
            "CONGELADO|ORGANICO|ORG|PICADO|CONSERVA|" + READY_MEALS),
        BasicItem.of(
            "vagem",
            "Vagem",
            AISLE,
            Measure.KG,
            "1",
            "^VAGEM\\b",
            "CONGELADA|CONG|ORGANICA|ORG|PICADA|HOLANDESA|FRANCESA|LATA|DAUCY|FINA|CONSERVA|" + READY_MEALS)
            .alsoKnownAs("vagem macarrão"),
        BasicItem.of(
            "repolho-verde",
            "Repolho verde",
            AISLE,
            Measure.KG,
            "1",
            "^REPOLHO\\b",
            "ROXO|ORGANICO|ORG|PICADO|RALADO|FATIADO|PROCESSADO|MINI|CONSERVA|HIGIENIZADO|[0-9]+(?:G|GR)|UNIDADE"
                    + "|UN|" + READY_MEALS)
            .alsoKnownAs("repolho"),
        BasicItem.of(
            "alho",
            "Alho",
            AISLE,
            Measure.KG,
            "0.2",
            "^ALHO\\b",
            "PORO|PORRO|PO|TRITURADO|TRIT|FRITO|GRANULADO|GRAN|PASTA|DESCASCADO|DESC|FLOCOS|OLEO|NEGRO|SAL"
                    + "|DESIDRATADO|PICADO|MOLHO|CONSERVA|ORGANICO|MISTURA|PIMENTA|CEBOLA|MOIDO|AZEITE|ASSADO|PAO"
                    + "|DENTE|DENTES|CREME|LAMINADO|CROCANTE|TEMP|AMASSADO|LASCAS|CONGELAD[AO]|TORRADO|TOSTADO|ERVA"
                    + "|CONSER[A-Z]*|AREA|CAPONE|FRIT|GRANOLADO|" + READY_MEALS)
            .alsoKnownAs("alho a granel", "cabeça de alho"),
        BasicItem.of(
            "cebola-roxa",
            "Cebola roxa",
            AISLE,
            Measure.KG,
            "1",
            "^CEBOLA\\b(?=.*\\bROXA\\b)",
            "ORGANICA|ORG|PICADA|CONSERVA|FATIADA|CARAMELIZADA|CRISPY|PROCESSADA|" + READY_MEALS),
        BasicItem.of(
            "alface-crespa",
            "Alface crespa",
            AISLE,
            Measure.UN,
            "1",
            "^ALFACE\\b(?=.*\\bCRESPA\\b)",
            "AMERICANA|ROXA|MIMOSA|ORGANICA|ORG|MIX|HIGIENIZADA|HIG|LAVADA|LISA|PICADA|BABY|PROCESSADA|MINI"
                    + "|[0-9]+(?:G|GR)|PRONTA|HIGIENIZADO")
            .alsoKnownAs("alface")
            .soldByThePiece(),
        BasicItem.of(
            "alface-americana",
            "Alface americana",
            AISLE,
            Measure.UN,
            "1",
            "^ALFACE\\b(?=.*\\bAMERICANA\\b)",
            "CRESPA|ROXA|MIMOSA|ORGANICA|ORG|MIX|HIGIENIZADA|HIG|LAVADA|LISA|PICADA|BABY|PROCESSADA|MINI"
                    + "|[0-9]+(?:G|GR)|PRONTA|HIFIENIZADA|HIGIENIZADO")
            .alsoKnownAs("alface")
            .soldByThePiece(),
        BasicItem.of(
            "couve",
            "Couve-manteiga",
            AISLE,
            Measure.UN,
            "1",
            "^COUVE\\b(?=.*\\b(?:MANTEIGA|MACO|MOLHO|UNIDADE|UN)\\b)",
            "FLOR|BRUXELAS|CHINESA|PICADA|FATIADA|RALADA|ORGANICA|ORG|HIGIENIZADA|HIG|CONGELADA|PROCESSADA"
                    + "|MINEIRA|[0-9]+(?:G|GR)|CORTADA|LAVADA|SALADA")
            .alsoKnownAs("couve", "couve manteiga", "maço de couve")
            .soldByThePiece(),
        BasicItem.of(
            "couve-flor",
            "Couve-flor",
            AISLE,
            Measure.UN,
            "1",
            "^COUVE FLOR\\b",
            "CONGELADA|CONG|ORGANICA|ORG|FLORETES?|ROXA|DAUCY|BROCOLIS|ARROZ|[0-9]+(?:G|GR|KG)|PRECO|GRANO"
                    + "|COPACOL|SWIFT|SEARA|SUPERGELADO|CONGELADO|GRAMAS|FRESCCUTFRUT|MANTEIGA")
            .alsoKnownAs("couve flor")
            .soldByThePiece(),
        BasicItem.of(
            "cheiro-verde",
            "Cheiro-verde",
            AISLE,
            Measure.UN,
            "1",
            "^CHEIRO VERDE\\b|^(?:SALSA|CEBOLINHA) (?:E )?(?:CEBOLINHA|SALSA)\\b",
            "DESIDRATAD[AO]|ORGANIC[AO]|ORG|PICAD[AO]|CONGELADO|TEMPERO|KITANO|[0-9]+(?:G|GR)|HIG[A-Z]*|FLOCOS"
                    + "|SECO|INDIAS|AROMA|KG|PRECO")
            .alsoKnownAs("cheiro verde", "salsinha e cebolinha")
            .soldByThePiece(),
        BasicItem.of(
            "cebolinha",
            "Cebolinha",
            AISLE,
            Measure.UN,
            "1",
            "^CEBOLINHA\\b",
            "SALSA|CONSERVA|DESIDRATADA|ORGANICA|ORG|PICADA|CHEIRO|FLOCOS|TURMA|CRISTAL|VIDRO|VINAGRE|HEMMER"
                    + "|[0-9]+(?:G|GR)|BRANCA|AGRIDOCE|TEMPERADA|POUCH|PRECO")
            .soldByThePiece(),
        BasicItem.of(
            "coentro",
            "Coentro",
            AISLE,
            Measure.UN,
            "1",
            "^COENTRO\\b",
            "GRAO|GRAOS|MOIDO|PO|ORGANICO|ORG|DESIDRATADO|PICADO|SEMENTE|[0-9]+(?:G|GR)|KITANO|CONDIMENTO"
                    + "|MOLHO PRONTO|KISABOR|CEBOLINHA")
            .soldByThePiece(),
        BasicItem.of(
            "limao-taiti",
            "Limão-taiti",
            AISLE,
            Measure.KG,
            "1",
            "^LIMAO\\b",
            "SICILIANO|SIC|GALEGO|CRAVO|ORGANICO|ORG|SUCO|CAPETA|ESPREMEDOR|DESIDRATADO|PO|ROSA|CAIPIRA|AROMA"
                    + "|CONCENTRADO|LIMPADOR|REFRESCO|KAFFIR|PEPPER|ESPREMIDO|SUMO|CRISTALIZADO|ERVAS|ZARATE"
                    + "|CONSERVA|PIMENTA|" + READY_MEALS)
            .alsoKnownAs("limão", "limão taiti"),
        BasicItem.of(
            "laranja-pera",
            "Laranja-pera",
            AISLE,
            Measure.KG,
            "1",
            "^LARANJA\\b(?=.*\\b(?:PERA|PER)\\b)",
            "LIMA|BAHIA|SELETA|ORGANICA|ORG|SUCO|DESIDRATADA|CRISTALIZADA|" + READY_MEALS)
            .alsoKnownAs("laranja", "laranja pera"),
        BasicItem.of(
            "laranja-lima",
            "Laranja-lima",
            AISLE,
            Measure.KG,
            "1",
            "^LARANJA\\b(?=.*\\bLIMA\\b)",
            "PERSIA|ORGANICA|ORG|SUCO|" + READY_MEALS)
            .alsoKnownAs("laranja lima"),
        BasicItem.of(
            "maca",
            "Maçã vermelha",
            AISLE,
            Measure.KG,
            "1",
            "^MACA\\b(?=.*\\b(?:GALA|FUJI|NACIONAL|NAC|GRANEL|KG|RED|ARGENTINA|VERMELHA|TURMA|MONICA)\\b)",
            "VERDE|SMITH|GRANNY|ORGANICA|ORG|DESIDRATADA|SECA|CHIPS|CRISP|PERUANA|PO|VINAGRE|CHA|AMOR|PINK"
                    + "|VITAMINA|PINK LADY|PURE|CANELA|POUCH|GRANNYSMITH|" + READY_MEALS)
            .alsoKnownAs("maçã", "maçã gala", "maçã fuji"),
        BasicItem.of(
            "mamao-formosa",
            "Mamão formosa",
            AISLE,
            Measure.KG,
            "1",
            "^MAMAO\\b(?=.*\\b(?:FORMOSA|FORM)\\b)",
            "PEDACO|CORTADO|ORGANICO|ORG|CUBOS|PAPAYA|PICADO|FATIADO|UVA|DESCASCADO|" + READY_MEALS)
            .alsoKnownAs("mamão"),
        BasicItem.of(
            "mamao-papaia",
            "Mamão papaia",
            AISLE,
            Measure.KG,
            "1",
            "^MAMAO\\b(?=.*\\b(?:PAPAIA|PAPAYA|HAVAI|HAWAI|HAVAY|HAWAY|PAP)\\b)|^PAPAYA\\b",
            "ORGANICO|ORG|CREME|CUBOS|PICADO|FORMOSA|CASSIS|CORTADO|" + READY_MEALS)
            .alsoKnownAs("mamão", "mamão havaí", "mamão papaya"),
        BasicItem.of(
            "manga",
            "Manga",
            AISLE,
            Measure.KG,
            "1",
            "^MANGA\\b(?=.*\\b(?:TOMMY|TOMY|TOMI|TOM|TOMMI|PALMER|PALMA|KG|PALM)\\b)",
            "ESPADA|ORGANICA|ORG|CONGELADA|CUBOS|POLPA|DESIDRATADA|PICADA|BORRACHA|LONGA|CAMISA|CHUTNEY"
                    + "|CORTADINHA|FATIADA|ROSA|BOURBON|" + READY_MEALS)
            .alsoKnownAs("manga palmer", "manga tommy"),
        BasicItem.of(
            "melancia",
            "Melancia",
            AISLE,
            Measure.KG,
            "1",
            "^MELANCIA\\b",
            "BABY|MINI|PINGO|PEDACO|CORTADA|CUBOS|ORGANICA|FATIA|METADE|PICADA|SEMENTE|SEM SEM[A-Z]*|S SEM[A-Z]*"
                    + "|UNIDADE|TAMBAQUI|BANDA|AMARELA|GOMA|CORTADINHA|FAVO|DECORADA|GOLD|" + READY_MEALS),
        BasicItem.of(
            "melao-amarelo",
            "Melão amarelo",
            AISLE,
            Measure.KG,
            "1",
            "^MELAO\\b",
            "ORANGE|CANTALOUPE|CANTA[A-Z]*|GALIA|SAPO|PELE|REI|CHARANTAIS|DINO|ORGANICO|CORTADO|CUBOS|REDINHA"
                    + "|REDE|PEDACO|MINI|PICADO|BABY|GAUCHO|CAIPIRA|SAO CAETANO|ESPANHOL|MATISSE|NET|CORTADINHO"
                    + "|FATIADO|MIX|LEMON|MATICIE|DECORADO|" + READY_MEALS)
            .alsoKnownAs("melão"),
        BasicItem.of(
            "abacaxi",
            "Abacaxi",
            AISLE,
            Measure.UN,
            "1",
            "^ABACAXI\\b",
            "CALDA|DESCASCADO|DESC|RODELAS?|CORTADO|CUBOS|PEDACOS|ORGANICO|DESIDRATADO|LATA|CRISTALIZADO|POLPA"
                    + "|PICADO|KG|PRECO|[0-9]+(?:G|GR|KG)|FATIADO|DOCE EM|GOLD|GELADO|SECO|DOCILE|BALA|CANUDINHO"
                    + "|PEPE")
            .alsoKnownAs("abacaxi pérola", "abacaxi havaí")
            .soldByThePiece(),
        BasicItem.of(
            "abacate",
            "Abacate",
            AISLE,
            Measure.KG,
            "1",
            "^ABACATE\\b",
            "AVOCADO|ORGANICO|ORG|AZEITE|OLEO|CREME|GUACAMOLE|AVOC|CAPILAR|PASTA|" + READY_MEALS),
        BasicItem.of(
            "maracuja",
            "Maracujá azedo",
            AISLE,
            Measure.KG,
            "1",
            "^MARACUJA\\b",
            "DOCE|POLPA|ORGANICO|ORG|CONCENTRADO|CHA|PASSIFLORA|SILVESTRE|" + READY_MEALS)
            .alsoKnownAs("maracujá"),
        BasicItem.of(
            "goiaba",
            "Goiaba vermelha",
            AISLE,
            Measure.KG,
            "1",
            "^GOIABA\\b",
            "BRANCA|CALDA|ORGANICA|ORG|DOCE|POLPA|DESIDRATADA|CROCANTE|CORTADA|" + READY_MEALS)
            .alsoKnownAs("goiaba"),
        BasicItem.of(
            "pera",
            "Pera",
            AISLE,
            Measure.KG,
            "1",
            "^PERA\\b",
            "ASIATICA|PORTUGUESA|CALDA|ORGANICA|DESIDRATADA|BEBE|BRINQUEDO|" + READY_MEALS)
            .alsoKnownAs("pera williams"),
        BasicItem.of(
            "tangerina",
            "Tangerina ou ponkan",
            AISLE,
            Measure.KG,
            "1",
            "^(?:TANGERINA|PONKAN|PONCAN|MEXERICA|BERGAMOTA|MURCOTE)\\b",
            "IMPORTADA|ORGANICA|ORG|DESCASCADA|CLEMENTINA|SUCO|IMP|ESPANHOLA|DEKOPON|" + READY_MEALS)
            .alsoKnownAs("mexerica", "ponkan", "bergamota", "tangerina"),
        BasicItem.of(
            "kiwi",
            "Kiwi",
            AISLE,
            Measure.KG,
            "1",
            "^(?:KIWI|QUIWI)\\b",
            "GOLD|AMARELO|ORGANICO|XAROPE|CALDA|DESIDRATADO|MINI|BABY|CORTADO|" + READY_MEALS),
        BasicItem.of(
            "morango",
            "Morango",
            AISLE,
            Measure.KG,
            "0.25",
            "^MORANGO\\b",
            "CONGELADO|CONG|ORGANICO|ORG|DESIDRATADO|CALDA|CRISP|LIOFILIZADO|CHOCOLATE|CHOC|PO|TRUFADO|COBERTO"
                    + "|SECO|CREME|DO AMOR|CONGELADA|FONDUE|FRUTA|CORTADINHO|" + READY_MEALS),
        BasicItem.of(
            "uva-sem-semente",
            "Uva sem semente",
            AISLE,
            Measure.KG,
            "0.5",
            "^UVA\\b(?=.*\\b(?:SEM SEM[A-Z]*|S SEM[A-Z]*|THOMPSON|CRIMSON|VITORIA|SWEET|THOMPS[A-Z]*)\\b)",
            "PASSAS?|ORGANICA|IMPORTADA|SUCO|CHA|CONGELADA|" + READY_MEALS)
            .alsoKnownAs("uva"),
        BasicItem.of(
            "tomate-cereja",
            "Tomate cereja ou grape",
            AISLE,
            Measure.KG,
            "0.2",
            "^TOMATE\\b(?=.*\\b(?:CEREJA|GRAPE|SWEET|CER)\\b)",
            "ORGANICO|ORG|MOLHO|SECO|CONSERVA|AMARELO|COLORIDO|PELADO|MIX|LATA|CONFIT|MINI ITALIANO|AZEITE|CIRIO"
                    + "|POMODORINI|RAVELLO|" + READY_MEALS)
            .alsoKnownAs("tomatinho", "tomate cereja", "tomate grape"),
        BasicItem.of(
            "milho-verde-espiga",
            "Milho verde em espiga",
            AISLE,
            Measure.KG,
            "0.6",
            "^MILHO\\b(?=.*\\b(?:ESPIGA|BANDEJA|BDJ|IN NATURA|WATANABE|SUGUIMOTO|TREBESCHI)\\b)",
            "CONSERVA|LATA|CONGELADO|CONG|PRE|COZIDO|VAPOR|MINI|ORGANICO|PIPOCA|MANTEIGA|VACUO|" + READY_MEALS)
            .alsoKnownAs("milho verde", "espiga de milho"));

    private ProduceItems() {}
}
