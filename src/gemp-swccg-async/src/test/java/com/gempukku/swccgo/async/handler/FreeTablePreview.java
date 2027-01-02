package com.gempukku.swccgo.async.handler;

import com.gempukku.polling.LongPollingSystem;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.SwccgoHttpRequestHandler;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.db.IpBanDAO;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpContentCompressor;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.QueryStringDecoder;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The free table with its real server part over real HTTP, and without a database: for looking at the page and playing at it in
 * browsers while working on it (docs/free-table.md). It does nothing unless FREE_TABLE_PORT is set:
 *
 * <pre>FREE_TABLE_PORT=8877 mvn -pl gemp-swccg-async -am test -Dtest=FreeTablePreview -Dsurefire.failIfNoSpecifiedTests=false</pre>
 *
 * Then open http://localhost:8877/as/Bill and, in another browser, http://localhost:8877/as/Lisa. The decks are the sample
 * decks. The tables are kept in FREE_TABLE_FOLDER, so that stopping and starting it is a restart. It stops after
 * FREE_TABLE_MINUTES (10).
 */
public class FreeTablePreview {
    private static final Path WEB = Paths.get("src", "main", "web"), DECKS = Paths.get("..", "db-scripts", "sample_decks.sql");

    @Test
    public void serve() throws Exception {
        String port = System.getenv("FREE_TABLE_PORT"), folder = System.getenv("FREE_TABLE_FOLDER");
        Assumptions.assumeTrue(port != null, "set FREE_TABLE_PORT to look at the page");
        start(Integer.parseInt(port), folder == null ? Files.createTempDirectory("freetable").toFile() : new File(folder));
        Thread.sleep(60_000L * Integer.parseInt(System.getenv().getOrDefault("FREE_TABLE_MINUTES", "10")));
    }

    static void start(int port, File folder) throws Exception {
        GuestHandlerFixture f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        SwccgCardBlueprintLibrary library = new SwccgCardBlueprintLibrary();
        Map<String, SwccgDeck> decks = new LinkedHashMap<>();
        Matcher found = Pattern.compile("'Librarian'\\),'((?:[^']|'')*)','([^']*)'\\)").matcher(Files.readString(DECKS));
        while (found.find()) {
            SwccgDeck deck = new SwccgDeck(found.group(1).replace("''", "'"));
            String[] parts = found.group(2).split("\\|");
            for (String card : parts[0].split(","))
                deck.addCard(card);
            if (parts.length > 1 && !parts[1].isEmpty())
                for (String card : parts[1].split(","))
                    deck.addCardOutsideDeck(card);
            decks.put(deck.getDeckName(), deck);
        }
        DeckDAO deckDao = mock(DeckDAO.class);
        when(deckDao.getDeckForPlayer(any(), anyString())).thenAnswer(asked -> decks.get((String) asked.getArgument(1)));
        when(deckDao.getPlayerDeckNames(any())).thenReturn(decks.keySet());
        f.member("Librarian");
        f.context.put(DeckDAO.class, deckDao);
        f.context.put(SwccgCardBlueprintLibrary.class, library);
        f.context.put(SwccgoFormatLibrary.class, new SwccgoFormatLibrary(library));
        f.context.put(CollectionsManager.class, mock(CollectionsManager.class));
        f.context.put(GameRecorder.class, new GameRecorder(null, null, null, folder));
        IpBanDAO bans = mock(IpBanDAO.class);
        when(bans.getIpBans()).thenReturn(Set.of());
        when(bans.getIpPrefixBans()).thenReturn(Set.of());
        f.context.put(IpBanDAO.class, bans);
        Mockito.clearInvocations(deckDao, bans);

        LongPollingSystem polling = new LongPollingSystem();
        polling.start();
        Map<String, UriRequestHandler> parts = new LinkedHashMap<>();
        parts.put("freeTable", new FreeTableRequestHandler(f.context, polling));
        parts.put("chat", new ChatRequestHandler(f.context, polling));
        parts.put("cardFacts", new CardFactsRequestHandler(f.context));
        parts.put("guest", new GuestRequestHandler(f.context));
        DeckRequestHandler deckHandler = new DeckRequestHandler(f.context);
        WebRequestHandler web = new WebRequestHandler(WEB.toAbsolutePath() + "/", null);
        UriRequestHandler all = (uri, request, context, writer, ip) -> {
            if (uri.startsWith("/as/")) { // who this browser is
                String who = new QueryStringDecoder(uri).path().substring(4);
                writer.writeError(302, Map.of("Location", "/gemp-swccg/freetable.html", "Set-Cookie", f.member(who) + "; Path=/"));
                return;
            }
            if (uri.startsWith("/gemp-swccg/")) {
                web.handleRequest(uri.substring(12), request, context, writer, ip);
                return;
            }
            String path = uri.startsWith("/gemp-swccg-server/") ? uri.substring(19) : "";
            if (path.equals("deck/list") || path.equals("deck/libraryList")) {
                writer.writeXmlResponse(list(decks, library, path.equals("deck/list")));
                return;
            }
            if (path.startsWith("deck/cardDetails")) {
                deckHandler.handleRequest(path.substring(4), request, context, writer, ip);
                return;
            }
            for (Map.Entry<String, UriRequestHandler> part : parts.entrySet())
                if (path.startsWith(part.getKey())) {
                    part.getValue().handleRequest(new QueryStringDecoder(path.substring(part.getKey().length())).path(), request, context, writer, ip);
                    return;
                }
            throw new HttpProcessingException(404);
        };
        new ServerBootstrap().group(new NioEventLoopGroup(1), new NioEventLoopGroup()).channel(NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    public void initChannel(SocketChannel channel) {
                        channel.pipeline().addLast(new HttpServerCodec(), new HttpObjectAggregator(Short.MAX_VALUE), new HttpContentCompressor(), new SwccgoHttpRequestHandler(f.context, all));
                    }
                }).childOption(ChannelOption.TCP_NODELAY, true).bind("127.0.0.1", port).sync();
        System.out.println("http://localhost:" + port + "/as/Bill");
    }

    private static org.w3c.dom.Document list(Map<String, SwccgDeck> decks, SwccgCardBlueprintLibrary library, boolean own) throws Exception {
        org.w3c.dom.Document doc = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        org.w3c.dom.Element root = doc.createElement("decks");
        doc.appendChild(root);
        int count = 0;
        for (SwccgDeck deck : decks.values())
            if (!own || count++ % 9 == 0) {
                org.w3c.dom.Element one = doc.createElement(String.valueOf(deck.getSide(library)).equals("DARK") ? "darkDeck" : "lightDeck");
                one.appendChild(doc.createTextNode(deck.getDeckName()));
                root.appendChild(one);
            }
        return doc;
    }
}
