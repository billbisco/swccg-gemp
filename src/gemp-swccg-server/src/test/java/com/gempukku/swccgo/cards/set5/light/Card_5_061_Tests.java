package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_061_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("out", "5_61");
                    put("luke", "1_19");
                    put("obi", "1_21");
                    put("rifle", "1_153");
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
    public void OutOfSomewhereStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("out").getBlueprint();

        assertEquals("Out Of Somewhere", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side battles the Rebels at the Marketplace; Light Side may respond. */
    private void Battle(VirtualTableScenario scn, PhysicalCardImpl... characters) {
        var out = scn.GetLSCard("out");
        var obi = scn.GetLSCard("obi");
        var rifle = scn.GetLSCard("rifle");
        var vader = scn.GetDSCard("vader");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(out);
        scn.MoveCardsToLocation(dsLocation, vader);
        scn.MoveCardsToLocation(dsLocation, characters);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfLSReserveDeck(obi, rifle);
        scn.DSUseCardAction(dsLocation, "Initiate battle");
        scn.PassForceUseResponses();
    }

    @Test
    public void OutOfSomewhereDeploysCharacterAsReactFromReserveDeckIfOpponentHasMoreThanDoubleYourPower() {
        var scn = GetScenario();
        //power 6 against 1; Obi-Wan deploys for 5 Force
        var out = scn.GetLSCard("out");
        var obi = scn.GetLSCard("obi");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        Battle(scn, trooper);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(out);
        scn.PassAllResponses();
        scn.LSChooseCard(obi);
        scn.PassAllResponses();
        assertAtLocation(dsLocation, obi);
        assertEquals(force - 5, scn.GetLSForcePileCount());
        assertTrue(scn.IsParticipatingInBattle(obi));
    }

    @Test
    public void OutOfSomewhereMayNotBePlayedIfOpponentHasExactlyDoubleYourPower() {
        var scn = GetScenario();
        //power 6 against 3
        var out = scn.GetLSCard("out");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        Battle(scn, luke);
        assertEquals(3, scn.GetPower(luke));
        assertFalse(scn.LSCardPlayAvailable(out));
    }

    @Test
    public void OutOfSomewhereMayNotBePlayedInBattleYouInitiated() {
        var scn = GetScenario();
        var out = scn.GetLSCard("out");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(out);
        scn.MoveCardsToLocation(dsLocation, vader, trooper);
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(dsLocation, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(out));
    }
}
