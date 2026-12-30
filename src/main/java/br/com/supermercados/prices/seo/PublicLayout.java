package br.com.supermercados.prices.seo;

import java.util.List;

import org.jsoup.nodes.Element;

final class PublicLayout {

    private static final List<Link> HEADER_LINKS = List.of(
        new Link("Buscar preços", "/app/produtos"),
        new Link("Ofertas", "/ofertas"),
        new Link("Como funciona", "/como-funciona"),
        new Link("Planos", "/planos"),
        new Link("Dúvidas", "/duvidas"),
        new Link("Entrar", "/entrar"),
        new Link("Começar grátis", "/entrar?modo=cadastro"));

    private static final List<Link> FOOTER_LINKS = List.of(
        new Link("Ofertas da semana", "/ofertas"),
        new Link("Supermercados", "/app/supermercados"),
        new Link("Como funciona", "/como-funciona"),
        new Link("Planos", "/planos"),
        new Link("Dúvidas", "/duvidas"),
        new Link("Criar conta", "/entrar?modo=cadastro"),
        new Link("Termos de Uso", "/termos"),
        new Link("Privacidade", "/privacidade"));

    private static final String LINK_LIST_CLASS = "flex flex-wrap gap-x-4 gap-y-2 px-4 py-3 text-sm font-semibold";

    private PublicLayout() {}

    static Element page(String mainClass) {
        Element page = new Element("div").addClass("landing min-h-screen bg-[#f7f7f8] text-foreground");

        Element header = page.appendElement("header").addClass("public-navbar border-b border-border/60 bg-white");
        links(header.appendElement("nav").attr("aria-label", "Principal"), HEADER_LINKS);

        page.appendElement("main").attr("id", "conteudo-principal").addClass(mainClass);

        Element footer = page.appendElement("footer").addClass("landing-footer-band");
        footer.appendElement("p").text("Compare preços de supermercado antes de sair de casa.");
        links(footer.appendElement("nav").attr("aria-label", "Rodapé"), FOOTER_LINKS);

        return page;
    }

    static Element main(Element page) {
        return page.getElementById("conteudo-principal");
    }

    static Element breadcrumb(Element main, String current) {
        Element trail = main.appendElement("nav")
                .attr("aria-label", "Você está em")
                .addClass("mb-5 text-sm text-muted");

        trail.appendElement("a").attr("href", "/").text("Gomo");
        trail.appendElement("span").attr("aria-hidden", "true").text(" › ");
        trail.appendElement("span").text(current);

        return trail;
    }

    private static void links(Element nav, List<Link> links) {
        Element list = nav.appendElement("ul").addClass(LINK_LIST_CLASS);

        links.forEach(link -> list.appendElement("li")
                .appendElement("a")
                .attr("href", link.href())
                .text(link.label()));
    }

    private record Link(String label, String href) {}
}
