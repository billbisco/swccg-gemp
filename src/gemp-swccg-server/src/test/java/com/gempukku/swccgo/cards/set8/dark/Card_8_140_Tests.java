package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_140_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("card", "8_140");
                    put("storm", "1_194");
                    put("storm2", "1_194");
                    put("rifle", "1_312");
                    put("rifle2", "1_312");
                    put("atst", "8_172");
                }},
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DontMoveStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();
        assertEquals("Don't Move!", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    /** Dark initiates a battle with two armed stormtroopers against Luke and is offered responses. */
    private VirtualTableScenario Battle(boolean secondTrooperAboard) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var storm = scn.GetDSCard("storm");
        var storm2 = scn.GetDSCard("storm2");
        scn.StartGame();
        scn.MoveCardsToLocation(site, storm, storm2, scn.GetLSCard("luke"));
        scn.AttachCardsTo(storm, scn.GetDSCard("rifle"));
        scn.AttachCardsTo(storm2, scn.GetDSCard("rifle2"));
        if (secondTrooperAboard) {
            scn.MoveCardsToLocation(site, scn.GetDSCard("atst"));
            scn.BoardAsPassenger(scn.GetDSCard("atst"), storm2);
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return scn;
    }

    private void PlayWithDestiny(VirtualTableScenario scn, int destiny) {
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("card"));
        if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke"))) scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
    }

    @Test
    public void DontMoveHasNoEffectWithDestinyTwo() {
        var scn = Battle(false);
        PlayWithDestiny(scn, 2);
        assertEquals(3, scn.GetPower(scn.GetLSCard("luke")));
        assertFalse(scn.GetLSCard("luke").isCaptive());
    }

    @Test
    public void DontMoveMakesTargetPowerZeroWithDestinyFour() {
        var scn = Battle(false);
        PlayWithDestiny(scn, 4);
        assertEquals(0, scn.GetPower(scn.GetLSCard("luke")));
        assertFalse(scn.GetLSCard("luke").isCaptive());
    }

    @Test
    public void DontMoveCapturesTargetWithDestinyFive() {
        var scn = Battle(false);
        scn.PrepareDSDestiny(5);
        scn.DSPlayCard(scn.GetDSCard("card"));
        if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke"))) scn.DSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 12 && !scn.DSCaptureDecisionAvailable(); i++) scn.PassResponses();
        assertTrue(scn.DSCaptureDecisionAvailable());
    }

    @Test
    public void DontMoveRequiresBothArmedTroopersToBePresent() {
        var scn = Battle(true);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
}
