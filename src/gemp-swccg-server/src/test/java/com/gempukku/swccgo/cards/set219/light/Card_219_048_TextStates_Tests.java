package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.FireWeaponEffect;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Zero Hour / Liberation Of Lothal (219_48): older texts.  */
public class Card_219_048_TextStates_Tests extends ModernTextStateTestBase {
    private static StartingSetup start(String id) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return cards("objective", id, "lothal", "219_38", "temple", "219_41");
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                scn.LSChooseCard(scn.GetLSCard("temple"));
            }
        };
    }

    private VirtualTableScenario started(String id) {
        var scn = new VirtualTableScenario(cards("roost", "219_40", "tarkintown", "219_42", "sabine", "207_9", "zeb", "208_13", "hera", "204_3", "obiwan", "1_21", "ahsoka", "211_59", "harc", "7_20",
                "madakor", "12_1", "poe", "204_8", "finn", "204_1", "resistance", "211_28", "luke", "1_19", "trooper1", "1_28", "trooper2", "1_28", "trooper3", "1_28"),
                cards("maul", "11_54", "obsession", "1_194", "boba", "109_8", "rifle", "1_312", "vader", "1_168", "st1", "1_194", "vaderLuke", "9_133"),
                30, 30, start(id), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
        scn.StartGame();
        return scn;
    }

    private static final String FRONT = "Deploy Lothal system and a Lothal site. For remainder of game, Menace Fades and Projection Of A Skywalker are canceled. Jedi (except Ahsoka and Kanan), Resistance characters, and [Resistance] starships are deploy +1. Chopper, Ezra, Hera, Kanan, Sabine, and Zeb gain Phoenix Squadron. Once per turn, may [download] a Lothal site. Flip this card if Rebels control three Lothal locations (or you occupy three Lothal locations with Phoenix Squadron characters) and opponent controls no Lothal locations.";

    @Test
    public void ZeroHourOlderTexts() {
        var library = new SwccgCardBlueprintLibrary();
        for (String state : List.of("o", "o1")) {
            var front = library.getSwccgoCardBlueprint("219_48" + state);
            var back = library.getSwccgoCardBlueprint("219_48" + state + "_BACK");
            assertEquals(FRONT, front.getGameText());
            assertEquals("219_48", front.getTextState().currentId());
            assertEquals("219_48_BACK", back.getTextState().currentId());
            assertEquals(state.equals("o") ? "Printed" : "PC-E1", front.getTextState().label());
            assertEquals(front.getTextState().label(), back.getTextState().label());
            assertEquals(state.equals("o1"), back.getGameText().contains("Once per turn during battle, may add or subtract X"));
            assertEquals(state.equals("o"), back.getGameText().contains("Once per turn, may add or subtract X"));
        }
        assertEquals(LocalDate.of(2022, 8, 10), library.getSwccgoCardBlueprint("219_48o").getTextState().printedOn());
        assertEquals(LocalDate.of(2022, 9, 19), library.getSwccgoCardBlueprint("219_48o1").getTextState().printedOn());
    }

    @Test
    public void ZeroHourOlderTextsMakeJediAndResistanceDeployPlusOneButNotHarcOrEpisodeICards() {
        for (String id : List.of("219_48o", "219_48o1")) {
            var scn = started(id);
            assertEquals(5 + 1, scn.GetDeployCost(scn.GetLSCard("obiwan")));
            assertEquals(5, scn.GetDeployCost(scn.GetLSCard("ahsoka")));
            assertEquals(2, scn.GetDeployCost(scn.GetLSCard("harc")));
            assertEquals(2, scn.GetDeployCost(scn.GetLSCard("madakor")));
            assertEquals(4 + 1, scn.GetDeployCost(scn.GetLSCard("poe")));
            assertEquals(scn.GetLSCard("resistance").getBlueprint().getDeployCost().intValue() + 1, scn.GetDeployCost(scn.GetLSCard("resistance")));
            assertEquals(3, scn.GetDeployCost(scn.GetLSCard("luke")));
        }
    }

    private VirtualTableScenario flipped(String id) {
        var scn = started(id);
        scn.MoveLocationToTable(scn.GetLSCard("roost"));
        scn.MoveLocationToTable(scn.GetLSCard("tarkintown"));
        scn.MoveCardsToLocation(scn.GetLSCard("temple"), scn.GetLSCard("trooper1"));
        scn.MoveCardsToLocation(scn.GetLSCard("roost"), scn.GetLSCard("trooper2"));
        scn.MoveCardsToLocation(scn.GetLSCard("tarkintown"), scn.GetLSCard("trooper3"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        assertEquals(id + "_BACK", scn.GetLSCard("objective").getBlueprintId(false));
        return scn;
    }

    @Test
    public void LiberationOfLothalOlderTextsChangeBattleDestiny() {
        for (String id : List.of("219_48o", "219_48o1")) {
            var scn = flipped(id);
            var temple = scn.GetLSCard("temple");
            scn.MoveCardsToLocation(temple, scn.GetLSCard("sabine"), scn.GetDSCard("vader"));
            ready(scn, LS, Phase.BATTLE, 3);
            scn.LSStartBattleAndSkipToWeaponsSegment(temple);
            scn.PassWeaponsSegmentActions();
            scn.PrepareDSDestiny(5);
            useWhenOffered(scn, LS, scn.GetLSCard("objective"), "Subtract 1 from destiny");
            stepUntil(scn, scn::IsReachedDamageSegment);
            assertEquals(5 - 1 + 1, scn.GetDSTotalDestiny()); // Vader adds 1
        }
    }

    /** Dark Side fires a weapon with a weapon destiny outside battle. */
    private boolean offeredOutsideBattle(String id) {
        var scn = flipped(id);
        var temple = scn.GetLSCard("temple");
        scn.MoveCardsToLocation(temple, scn.GetLSCard("sabine"), scn.GetDSCard("st1"));
        scn.AttachCardsTo(scn.GetDSCard("st1"), scn.GetDSCard("rifle"));
        var rifle = scn.GetDSCard("rifle");
        ready(scn, DS, Phase.CONTROL, 5);
        scn.PrepareDSDestiny(1);
        TopLevelGameTextAction source = new TopLevelGameTextAction(rifle, DS, rifle.getCardId());
        scn.ExecuteAdHocEffect(DS, rifle, new FireWeaponEffect(source, rifle, false, Filters.sameCardId(scn.GetLSCard("sabine"))));
        boolean[] offered = {false};
        for (int i = 0; i < 40 && !scn.AwaitingLSControlPhaseActions(); i++) {
            offered[0] |= offered(scn, LS, scn.GetLSCard("objective"), "Subtract 1 from destiny");
            if (mayChoose(scn, DS, scn.GetLSCard("sabine"))) scn.DSChooseCard(scn.GetLSCard("sabine"));
            else step(scn);
        }
        assertFalse(scn.IsActiveBattle());
        return offered[0];
    }

    @Test
    public void LiberationOfLothalPrintedChangesOpponentsWeaponDestinyOutsideBattleToo() {
        assertTrue(offeredOutsideBattle("219_48o"));
        assertFalse(offeredOutsideBattle("219_48o1"));
    }
}
