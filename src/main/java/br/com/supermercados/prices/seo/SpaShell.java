package br.com.supermercados.prices.seo;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;

import org.jsoup.Jsoup;
import org.jsoup.nodes.DataNode;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
class SpaShell {

    private static final String ROOT_ID = "root";
    private static final String STATE_ID = "gomo-state";

    private final String indexFile;
    private final HeadTags headTags;
    private final ScriptJson json;

    private volatile Template template;

    SpaShell(@Value("${app.seo.index-file:}") String indexFile, HeadTags headTags, ScriptJson json) {
        this.indexFile = indexFile.strip();
        this.headTags = headTags;
        this.json = json;
    }

    boolean available() {
        return !indexFile.isEmpty() && Files.isRegularFile(Path.of(indexFile));
    }

    String render(PublicPage page) {
        Document document = template().document().clone();
        Element root = document.getElementById(ROOT_ID);

        headTags.write(document.head(), page.head());
        root.appendChild(page.body());

        if (page.state() != null) {root.after(stateScript(page.state()));}

        return document.outerHtml();
    }

    private Element stateScript(ServerState state) {
        return new Element("script")
                .attr("id", STATE_ID)
                .attr("type", "application/json")
                .appendChild(new DataNode(json.write(state)));
    }

    private Template template() {
        Path file = Path.of(indexFile);
        FileTime modified = lastModified(file);
        Template current = template;

        if (current != null && current.modified().equals(modified)) {return current;}

        Template loaded = new Template(modified, parse(file));
        template = loaded;

        return loaded;
    }

    private static Document parse(Path file) {
        try {
            Document document = Jsoup.parse(Files.readString(file));
            document.outputSettings().prettyPrint(false);

            return document;
        } catch (IOException exception) {
            throw new UncheckedIOException("Não deu para ler o index.html do frontend: " + file, exception);
        }
    }

    private static FileTime lastModified(Path file) {
        try {
            return Files.getLastModifiedTime(file);
        } catch (IOException exception) {
            throw new UncheckedIOException("O index.html do frontend não existe: " + file, exception);
        }
    }

    private record Template(FileTime modified, Document document) {}
}
