package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_043_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("giben", "14_43");
                    put("jarjar", "14_10");
                    put("tarpals", "14_7");
                    put("guard", "14_13");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                20, 20,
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
    public void NoGibenUpGeneralJarJarStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("giben").getBlueprint();

        assertEquals("No Giben Up, General Jar Jar!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side battles at the Marketplace; Light Side forfeits the character. */
    private void Forfeit(VirtualTableScenario scn, PhysicalCardImpl character) {
        var giben = scn.GetLSCard("giben");
        var vader = scn.GetDSCard("vader");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(giben);
        scn.MoveCardsToLocation(dsLocation, vader, character);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsLocation);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(character);
        scn.DSPass();
        scn.LSExpectDecision("ptional responses");
    }

    @Test
    public void NoGibenUpGeneralJarJarPlacesJustLostGunganInHand() {
        var scn = GetScenario();
        var giben = scn.GetLSCard("giben");
        var guard = scn.GetLSCard("guard");

        scn.StartGame();
        Forfeit(scn, guard);
        scn.LSPlayCard(giben);
        scn.PassAllResponses();
        assertInHand(guard);
        assertInZone(Zone.LOST_PILE, giben);
    }

    @Test
    public void NoGibenUpGeneralJarJarMayNotPlaceLostCharacterWhoIsNotGunganInHand() {
        var scn = GetScenario();
        var giben = scn.GetLSCard("giben");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        Forfeit(scn, trooper);
        assertFalse(scn.LSCardPlayAvailable(giben));
    }

    /** Light Side battles Vader at the Marketplace, holding the Interrupt. */
    private void Battle(VirtualTableScenario scn, PhysicalCardImpl... characters) {
        var giben = scn.GetLSCard("giben");
        var vader = scn.GetDSCard("vader");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(giben);
        scn.MoveCardsToLocation(dsLocation, vader);
        scn.MoveCardsToLocation(dsLocation, characters);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsLocation);
        scn.PassAllResponses();
    }

    @Test
    public void NoGibenUpGeneralJarJarAddsTwoBattleDestinyWithJarJarAndTarpalsInBattle() {
        var scn = GetScenario();
        var giben = scn.GetLSCard("giben");
        var jarjar = scn.GetLSCard("jarjar");
        var tarpals = scn.GetLSCard("tarpals");

        scn.StartGame();
        Battle(scn, jarjar, tarpals);
        int before = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(giben);
        scn.PassAllResponses();
        assertEquals(before + 2, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, giben);
    }

    @Test
    public void NoGibenUpGeneralJarJarMayNotAddBattleDestinyWithoutTarpals() {
        var scn = GetScenario();
        var giben = scn.GetLSCard("giben");
        var jarjar = scn.GetLSCard("jarjar");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        Battle(scn, jarjar, luke);
        assertFalse(scn.LSCardPlayAvailable(giben));
    }
}
