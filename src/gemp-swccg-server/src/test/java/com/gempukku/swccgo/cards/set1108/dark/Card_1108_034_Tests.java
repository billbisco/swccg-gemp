package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1108_034_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("xwing", "1_146");
                    put("cannon", "7_162");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("gela", "1108_34");
                    put("jabba", "6_109");
                    put("trooper", "1_194");
                    put("black3", "1_300");
                    put("system", "1_282");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void GelaYeensStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("gela").getBlueprint();

        assertEquals("Gela Yeens", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.SPECIAL_EDITION);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void GelaYeensAddsThreeToPowerOfWhatHePilots() {
        var scn = GetScenario();
        var black3 = scn.GetDSCard("black3");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), black3);
        scn.BoardAsPilot(black3, scn.GetDSCard("gela"));
        assertEquals(4, scn.GetPower(black3));
    }

    @Test
    public void GelaYeensMayNotBeTargetedByOpponentsWeapons() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var blaster = scn.GetLSCard("blaster");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("gela"), scn.GetDSCard("trooper"), scn.GetDSCard("jabba"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), blaster);
        scn.LSActivateForceCheat(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.LSUseCardAction(blaster, "Fire");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("trooper"), scn.GetDSCard("jabba")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("gela")));
    }

    private VirtualTableScenario SpaceBattle(String pilot) {
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"), scn.GetDSCard("black3"));
        scn.BoardAsPilot(scn.GetDSCard("black3"), scn.GetDSCard(pilot));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("cannon"));
        scn.LSActivateForceCheat(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        return scn;
    }

    @Test
    public void GelaYeensProtectsStarshipHePilotsFromWeapons() {
        var scn = SpaceBattle("gela");
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("cannon"), "Fire"));
    }

    @Test
    public void GelaYeensDoesNotProtectStarshipPilotedByAnother() {
        var scn = SpaceBattle("trooper");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("cannon"), "Fire"));
    }

    private VirtualTableScenario BattleWith(String partner) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("gela"), scn.GetDSCard(partner));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("luke")));
        assertEquals(7, scn.GetForfeit(scn.GetLSCard("luke")));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    @Test
    public void GelaYeensInBattleWithJabbaWeakensOpponentsCharactersThere() {
        var scn = BattleWith("jabba");
        assertEquals(1, scn.GetPower(scn.GetLSCard("luke")));
        assertEquals(5, scn.GetForfeit(scn.GetLSCard("luke")));
        assertEquals(3, scn.GetPower(scn.GetLSCard("leia")));
        assertEquals(6, scn.GetForfeit(scn.GetLSCard("leia")));
        assertEquals(3, scn.GetPower(scn.GetDSCard("jabba")));
        assertEquals(7, scn.GetForfeit(scn.GetDSCard("jabba")));
    }

    @Test
    public void GelaYeensInBattleWithoutJabbaWeakensNobody() {
        var scn = BattleWith("trooper");
        assertEquals(3, scn.GetPower(scn.GetLSCard("luke")));
        assertEquals(7, scn.GetForfeit(scn.GetLSCard("luke")));
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ywing", "1_147");
                    put("ion", "2_81");
                    put("han", "1_11");
                    put("blaster", "1_152");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("gela", "1108_34");
                    put("ship", "1_301");
                    put("other", "1_300");
                    put("pilot", "1_174");
                    put("dantooine", "1_282");
                    put("jabba", "6_109");
                    put("stormtrooper", "1_194");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void GelaYeensAsAPassengerDoesNotProtectTheStarship() {
        var scn = GetScenarioWithOtherCards();
        var gela = scn.GetDSCard("gela");
        var ship = scn.GetDSCard("ship");
        var dantooine = scn.GetDSCard("dantooine");
        var ywing = scn.GetLSCard("ywing");
        var ion = scn.GetLSCard("ion");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, ship, ywing);
        scn.BoardAsPassenger(ship, gela);
        scn.AttachCardsTo(ywing, ion);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dantooine);
        scn.LSUseCardAction(ion, "Fire");
        assertTrue(scn.LSHasCardChoiceAvailable(ship));
    }
}
