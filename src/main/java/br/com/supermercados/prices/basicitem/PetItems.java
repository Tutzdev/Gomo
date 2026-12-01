package br.com.supermercados.prices.basicitem;

import java.util.List;

final class PetItems {

    private static final String AISLE = "Pet";

    static final List<BasicItem> ALL = List.of(
        BasicItem.of(
            "racao-cao-adulto",
            "Ração para cães adultos",
            AISLE,
            Measure.KG,
            "1",
            "^(?:RACAO|ALIMENTO|RAC|ALIM)\\b(?=.*\\b(?:CAES|CAO|DOG|CACHORROS?|PEDIGREE|CHAMP|BILU|DOG CHOW"
                    + "|PURINA DOG|MAGNUS|FOSTER|BAW WAW|BAWWAW|HEROI|KDOG|KANINA|BONZO|SPECIAL DOG|BIRBO|FAMINTO"
                    + "|ATACAMA|AUTHORITY|BILLY DOG|PITUKAO)\\b)",
            "FILHOTES?|FILH|FIL|SACHE|SCH|LATA|PATE|UMIDA|UMIDO|GATOS?|CAT|SENIOR|PETISCO|BIFINHO|BISCROK"
                    + "|[0-9]{2}G|1[0-9]{2}G|1[0-9]{2}GR|[0-9]{2}GR|85G|100G|2[0-9]{2}G|290G|280G|PUPPY|LIGHT"
                    + "|CASTRADOS?|PREMIER|ROYAL|GOLDEN|MOLHO|7 ANOS|7|JUNIOR|WHISKAS|COZIDO|FARO|PASSAROS?|ORAL"
                    + "|DENTASTIX|LATINHA|VET|OSSO|BISCOITO|SACH")
            .alsoKnownAs("ração", "ração de cachorro", "ração pedigree"),
        BasicItem.of(
            "racao-gato-adulto",
            "Ração para gatos adultos",
            AISLE,
            Measure.KG,
            "1",
            "^(?:RACAO|ALIMENTO|RAC|ALIM)\\b(?=.*\\b(?:GATOS?|CAT|WHISKAS|FRISKIES|CAT CHOW|KITEKAT|FELINOS?"
                    + "|MAGNUS CAT|CHARMY|GRAN PLUS GATO|LOVE CAT|TOP CAT|ASTRO)\\b)",
            "FILHOTES?|FILH|SACHE|SCH|LATA|PATE|UMIDA|UMIDO|CAES|DOG|SENIOR|PETISCO|[0-9]{2}G|[0-9]{2}GR|85G"
                    + "|1[0-9]{2}G|CASTRADOS?|CAST|CASTR|KITTEN|PREMIER|ROYAL|GOLDEN|MOLHO|JUNIOR|LATINHA|DENTALIFE"
                    + "|TEMPTATIONS|SNACK|COZIDO|PURE|MOUSSE|280G|VET|CREME|7 ANOS|GRELHADO")
            .alsoKnownAs("ração", "ração de gato", "whiskas"),
        BasicItem.of(
            "sache-para-gato",
            "Sachê para gatos",
            AISLE,
            Measure.KG,
            "0.085",
            "^(?:RACAO|ALIMENTO|RAC|ALIM|SACHE|WHISKAS|FRISKIES|KITEKAT|FELIX)\\b(?=.*\\b(?:GATOS?|CAT|WHISKAS"
                    + "|FRISKIES|KITEKAT|FELIX|SHEBA)\\b)(?=.*\\b(?:SACHE|SCH|85G|85GR|80G|70G|SACH)\\b)",
            "FILHOTES?|FILH|LATA|CAES|DOG|PETISCO|TEMPTATIONS|KITTEN|PREMIER|ROYAL|GOLDEN|SNACK|DREAMIES"
                    + "|PATE LATA|KIT|40G|SHEBA|DENTALIFE")
            .alsoKnownAs("whiskas sachê", "sachê de gato"),
        BasicItem.of(
            "sache-para-cao",
            "Sachê para cães",
            AISLE,
            Measure.KG,
            "0.1",
            "^(?:RACAO|ALIMENTO|RAC|ALIM|SACHE|PEDIGREE)\\b(?=.*\\b(?:CAES|CAO|DOG|PEDIGREE|CHAMP|CESAR"
                    + "|CACHORROS?)\\b)(?=.*\\b(?:SACHE|SCH|100G|85G|100GR|85GR|SACH)\\b)",
            "FILHOTES?|FILH|LATA|GATOS?|CAT|WHISKAS|PETISCO|BIFINHO|BISCROK|PUPPY|PREMIER|ROYAL|GOLDEN|CESAR"
                    + "|SNACK|DENTASTIX|KIT|COZIDO|FARO")
            .alsoKnownAs("pedigree sachê", "sachê de cachorro"),
        BasicItem.of(
            "areia-para-gato",
            "Areia higiênica para gatos",
            AISLE,
            Measure.KG,
            "4",
            "^(?:AREIA|GRANULADO|GRAN|AREIA SANITARIA)\\b(?=.*\\b(?:GATOS?|SANITARI[AO]|HIGIENIC[AO]|PIPICAT|CAT"
                    + "|HIGIEN|CHALESCO|HIG|SANIT|FELINOS?|KETS?)\\b)",
            "SILICA|CRISTAL|MADEIRA|BIODEG[A-Z]*|PA|CAIXA|MILHO|MANDIOCA|VIVA VERDE|ECO")
            .alsoKnownAs("areia de gato", "pipicat"),
        BasicItem.of(
            "tapete-higienico",
            "Tapete higiênico para cães",
            AISLE,
            Measure.UN,
            "30",
            "^TAPETE\\b(?=.*\\b(?:HIGIENICO|HIG|HIGIEN|PET|CAES|SANITARIO)\\b)",
            "BANHEIRO|LAVAVEL|BANDEJA|BOX|ANTIDERRAPANTE|REUTILIZAVEL|SUPORTE|CASA")
            .alsoKnownAs("tapete de cachorro", "tapete pet"));

    private PetItems() {}
}
