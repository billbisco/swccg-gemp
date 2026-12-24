package com.gempukku.swccgo.game;

import com.gempukku.swccgo.ai.HeadlessReplayWriter;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.AttachAndConcealEffect;
import com.gempukku.swccgo.logic.effects.CaptureWithImprisonmentEffect;
import com.gempukku.swccgo.logic.effects.CaptureWithSeizureEffect;
import com.gempukku.swccgo.logic.effects.CollapseSiteEffect;
import com.gempukku.swccgo.logic.effects.CrashVehicleEffect;
import com.gempukku.swccgo.logic.effects.DamagePodracerEffect;
import com.gempukku.swccgo.logic.effects.DisarmCharacterEffect;
import com.gempukku.swccgo.logic.effects.FreezeCharacterEffect;
import com.gempukku.swccgo.logic.effects.GoMissingEffect;
import com.gempukku.swccgo.logic.effects.HitCardEffect;
import com.gempukku.swccgo.logic.effects.PutUndercoverEffect;
import com.gempukku.swccgo.logic.effects.SuspendCardUntilEndOfTurnEffect;
import com.gempukku.swccgo.logic.effects.TurnOffBinaryDroidEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.StandardEffect;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * The words the new table shows on cards (CardStates, swccg-guild/work#1458): each state is caused by the effect cards
 * cause it with, and read from what the page is sent. With -Dstates.out=folder the events are written as a replay, to
 * look at them on the page (tools/table-browser-check.py takes the file).
 */
public class CardStatesTests {
    private final Map<String, String> expected = new HashMap<>();
    private VirtualTableScenario scn;
    private String turn = "Choose Control action";

    @Test
    public void EveryStateHasItsWordOnThePage() throws Exception {
        //test1: one situation for each state, all on one table
        scn = new VirtualTableScenario(cards("luke:1_19 han:1_11 leia:1_17 chewie:2_3 ben:1_15 dutch:1_7 biggs:1_3 falcon:1_143 threepio:1_5 speeder:3_68 podracer:11_47 droid:2_12"),
                cards("vader:1_168 trooper:1_194 prison:1_284 effect:4_116 other:1_194 spy:1_177 site:1_290 system:1_289 destroyer:2_155 tractor:2_115"), 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation, StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts, StartingSetup.NoLSShields, StartingSetup.NoDSShields, "open");
        scn.StartGame();
        PhysicalCardImpl site = scn.GetLSStartingLocation(), prison = scn.GetDSCard("prison"), collapsed = scn.GetDSCard("site");
        scn.MoveLocationToTable(prison);
        scn.MoveLocationToTable(collapsed);
        scn.MoveCardsToLocation(site, ls("luke"), ls("han"), ls("leia"), ls("chewie"), ls("ben"), ls("dutch"), ls("biggs"), ls("speeder"), ls("droid"),
                ds("vader"), ds("trooper"), ds("other"), ds("spy"));
        scn.MoveLocationToTable(ds("system"));
        scn.MoveCardsToLocation(ds("system"), ds("destroyer"), ls("falcon"));
        scn.AttachCardsTo(ds("destroyer"), ds("tractor"));
        scn.BoardAsPassenger(ls("falcon"), ls("threepio"));
        scn.MoveCardsToDSSideOfTable(ds("effect"));
        scn.MoveCardsToLSSideOfTable(ls("podracer"));
        scn.SkipToDSTurn(Phase.CONTROL);
        HeadlessReplayWriter page = new HeadlessReplayWriter(Files.createTempDirectory("card-states"));
        page.attach(scn.game(), Arrays.asList(scn.LS, scn.DS));

        PhysicalCardImpl vader = ds("vader");
        cause("luke", "Missing", ls("luke"), action -> new GoMissingEffect(action, ls("luke")));
        cause("leia", "Captive", ls("leia"), action -> new CaptureWithSeizureEffect(action, ls("leia"), ds("trooper")));
        cause("chewie", "Imprisoned", ls("chewie"), action -> new CaptureWithImprisonmentEffect(action, ls("chewie"), prison, false, false));
        cause("spy", "Undercover", ds("spy"), action -> new PutUndercoverEffect(action, ds("spy")));
        cause("ben", "Concealed", ls("ben"), action -> new AttachAndConcealEffect(action, ls("ben"), site));
        cause("speeder", "Crashed", ls("speeder"), action -> new CrashVehicleEffect(action, ls("speeder"), vader));
        cause("podracer", "Damaged", ls("podracer"), action -> new DamagePodracerEffect(action, ls("podracer")));
        cause("effect", "Suspended", ds("effect"), action -> new SuspendCardUntilEndOfTurnEffect(action, ds("effect")));
        cause("site", "Collapsed", collapsed, action -> new CollapseSiteEffect(action, collapsed));
        cause("dutch", "Disarmed", ls("dutch"), action -> new DisarmCharacterEffect(action, ls("dutch"), vader));
        cause("biggs", "Frozen", ls("biggs"), action -> new FreezeCharacterEffect(action, ls("biggs")));
        cause("droid", "Off", ls("droid"), action -> new TurnOffBinaryDroidEffect(action, ls("droid")));
        scn.gameState().captureStarship(scn.game(), ls("falcon"), ds("destroyer"));
        // Its passenger keeps it from being stolen, the tractor beam from getting free
        expect("Captured", ls("falcon"));
        next();
        // Outside a battle a character that is hit is lost at once
        scn.DSPass();
        turn = "Choose Battle action";
        next();
        scn.DSInitiateBattle(site);
        turn = "Choose weapons segment action";
        next();
        cause("han", "Hit", ls("han"), action -> new HitCardEffect(action, ls("han"), vader));
        assertEquals("every state, and no other card", expected, sent());
        assertFalse(sent().containsKey(String.valueOf(ds("other").getCardId())));

        String folder = System.getProperty("states.out");
        if (folder != null)
            for (Map.Entry<String, Path> file : page.finish(null, null, null, null, null).replayFiles.entrySet())
                Files.move(file.getValue(), Files.createDirectories(Path.of(folder)).resolve("states-" + (file.getKey().equals(scn.LS) ? "light" : "dark") + ".xml.gz"), StandardCopyOption.REPLACE_EXISTING);
    }

    private static HashMap<String, String> cards(String list) {
        HashMap<String, String> cards = new HashMap<>();
        for (String card : list.split(" "))
            cards.put(card.split(":")[0], card.split(":")[1]);
        return cards;
    }

    private PhysicalCardImpl ls(String name) {
        return scn.GetLSCard(name);
    }

    private PhysicalCardImpl ds(String name) {
        return scn.GetDSCard(name);
    }

    private void expect(String word, PhysicalCardImpl card) {
        expected.put(String.valueOf(card.getCardId()), word);
    }

    private void cause(String name, String word, PhysicalCardImpl card, Function<Action, StandardEffect> effect) {
        PhysicalCardImpl source = ds("vader");
        TopLevelGameTextAction action = new TopLevelGameTextAction(source, scn.DS, source.getCardId());
        action.appendEffect(effect.apply(action));
        scn.carryOutEffectInPhaseActionByPlayer(scn.DS, action);
        next();
        expect(word, card);
        assertEquals(name, word, sent().get(String.valueOf(card.getCardId())));
    }

    /** Everything is passed until the Dark Side player may act again. */
    private void next() {
        for (int i = 0; i < 30; i++) {
            if (scn.DSGetDecision() != null && scn.DSGetDecision().getText().toLowerCase(java.util.Locale.ROOT).startsWith(turn.toLowerCase(java.util.Locale.ROOT)))
                return;
            if (scn.GetCurrentDecision().getText().toLowerCase(java.util.Locale.ROOT).contains("required"))
                scn.PlayerDecided(scn.GetDecidingPlayer(), scn.GetCurrentDecision().getDecisionParameters().get("actionId")[0]);
            else if (scn.DSGetDecision() != null) scn.DSPass();
            else if (scn.LSGetDecision() != null) scn.LSPass();
        }
        throw new IllegalStateException("Dark Side does not get to act: " + (scn.DSGetDecision() == null ? scn.LSGetDecision().getText() : scn.DSGetDecision().getText()));
    }

    private Map<String, String> sent() {
        Map<String, String> words = new HashMap<>();
        scn.game().getGameStats().updateGameStats(scn.game());
        scn.game().getGameStats().getCardStates().forEach((card, word) -> words.put(String.valueOf(card), word));
        return words;
    }
}
