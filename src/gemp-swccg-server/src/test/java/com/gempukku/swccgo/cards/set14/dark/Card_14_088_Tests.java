package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Sil Unch */
public class Card_14_088_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("falcon", "1_143"); // Millennium Falcon
                }},
                new HashMap<>() {{
                    put("card", "14_88"); // Sil Unch
                    put("battleship", "12_184"); // Trade Federation Battleship
                    put("avenger", "4_172"); // TIE Avenger
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SilUnchStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Sil Unch", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.THEED_PALACE);
            add(Icon.PILOT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(Species.NEIMOIDIAN, card.getSpecies());
    }

    @Test
    public void SilUnchPilotingBattleshipAddsThreeToPowerAndGivesImmunityToAttritionAndBattleDestiny() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var falcon = scn.GetLSCard("falcon");
        var battleship = scn.GetDSCard("battleship");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, battleship, falcon, xwing);
        int power = scn.GetPower(battleship);
        assertEquals(0, Immunity(scn, battleship), scn.epsilon);
        scn.BoardAsPilot(battleship, card);
        assertEquals(power + 3, scn.GetPower(battleship));
        assertEquals(4, Immunity(scn, battleship), scn.epsilon);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertTrue(scn.GetDSAbilityAtLocation(dsSite) < 4);
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void SilUnchPassengerOnBattleshipStillGivesImmunityAndDestinyButNoPower() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var battleship = scn.GetDSCard("battleship");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, battleship, xwing);
        int power = scn.GetPower(battleship);
        scn.BoardAsPassenger(battleship, card);
        assertEquals(power, scn.GetPower(battleship));
        assertEquals(4, Immunity(scn, battleship), scn.epsilon);
    }

    @Test
    public void SilUnchPilotingAnotherStarshipOnlyAddsPower() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var avenger = scn.GetDSCard("avenger");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, avenger, xwing);
        scn.BoardAsPilot(avenger, card);
        assertEquals(2 + 3, scn.GetPower(avenger));
        assertEquals(0, Immunity(scn, avenger), scn.epsilon);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(0, scn.GetDSBattleDestinyCount());
    }

    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl starship) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), starship);
    }
}
