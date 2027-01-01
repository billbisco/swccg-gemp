package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ywing", "1_147");
                    put("ion", "2_81");
                    put("han", "1_11");
                    put("blaster", "1_152");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("gela", "1230_6");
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
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void GelaYeensAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var gela = scn.GetDSCard("gela");
        var ship = scn.GetDSCard("ship");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, ship);
        int withoutGela = scn.GetPower(ship);
        scn.BoardAsPilot(ship, gela);
        assertEquals(withoutGela + 3, scn.GetPower(ship));
    }

    @Test
    public void GelaYeensMayNotBeTargetedByOpponentsWeapons() {
        var scn = GetScenario();
        var gela = scn.GetDSCard("gela");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var han = scn.GetLSCard("han");
        var blaster = scn.GetLSCard("blaster");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, gela, stormtrooper, han);
        scn.AttachCardsTo(han, blaster);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.LSUseCardAction(blaster, "Fire");
        assertTrue(scn.LSHasCardChoiceAvailable(stormtrooper));
        assertFalse(scn.LSHasCardChoiceAvailable(gela));
    }

    @Test
    public void GelaYeensProtectsAStarshipHePilotsFromOpponentsWeapons() {
        var scn = GetScenario();
        var gela = scn.GetDSCard("gela");
        var ship = scn.GetDSCard("ship");
        var other = scn.GetDSCard("other");
        var pilot = scn.GetDSCard("pilot");
        var dantooine = scn.GetDSCard("dantooine");
        var ywing = scn.GetLSCard("ywing");
        var ion = scn.GetLSCard("ion");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, ship, other, ywing);
        scn.BoardAsPilot(ship, gela);
        scn.BoardAsPilot(other, pilot);
        scn.AttachCardsTo(ywing, ion);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dantooine);
        scn.LSUseCardAction(ion, "Fire");
        assertTrue(scn.LSHasCardChoiceAvailable(other));
        assertFalse(scn.LSHasCardChoiceAvailable(ship));
    }

    @Test
    public void GelaYeensAsAPassengerDoesNotProtectTheStarship() {
        var scn = GetScenario();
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

    @Test
    public void GelaYeensInBattleWithJabbaReducesOpponentsCharactersAtSameSite() {
        var scn = GetScenario();
        var gela = scn.GetDSCard("gela");
        var jabba = scn.GetDSCard("jabba");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, gela, jabba, han);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        int hanPower = scn.GetPower(han);
        int hanForfeit = scn.GetForfeit(han);
        int leiaPower = scn.GetPower(leia);
        int gelaPower = scn.GetPower(gela);
        scn.SkipToPhase(Phase.BATTLE);
        assertEquals(hanPower, scn.GetPower(han)); //not before the battle
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(hanPower - 2, scn.GetPower(han));
        assertEquals(hanForfeit - 2, scn.GetForfeit(han));
        assertEquals(leiaPower, scn.GetPower(leia));
        assertEquals(gelaPower, scn.GetPower(gela));
    }

    @Test
    public void GelaYeensInBattleWithoutJabbaReducesNobody() {
        var scn = GetScenario();
        var gela = scn.GetDSCard("gela");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, gela, stormtrooper, han);
        int hanPower = scn.GetPower(han);
        int hanForfeit = scn.GetForfeit(han);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(hanPower, scn.GetPower(han));
        assertEquals(hanForfeit, scn.GetForfeit(han));
    }
}
