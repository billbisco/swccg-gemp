package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Obi-Wan In Radiant VII */
public class Card_601_249_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ywing", "1_147"); // Y-wing
                    put("biggs", "1_3"); // Biggs Darklighter
                    put("trooper", "1_28"); // Rebel Trooper
                    put("card", "601_249"); // Obi-Wan In Radiant VII
                }},
                new HashMap<>() {{
                    put("infiltrator", "12_182"); // Maul's Sith Infiltrator
                    put("maul", "11_54"); // Darth Maul
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ObiWanInRadiantVIIStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Obi-Wan In Radiant VII", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.LEGACY_BLOCK_5);
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.REPUBLIC);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.CORELLIAN_REPUBLIC_CRUISER);
        }});
    }
    @Test
    public void ObiWanInRadiantVIIPermanentPilotObiWanProvidesAbilitySixAndOnePilotMayBeAdded() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(6, scn.GetLSAbilityAtLocation(scn.GetDSStartingLocation()));
        scn.MoveCardsToLSHand(scn.GetLSCard("biggs"), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("biggs"));
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("biggs")));
        scn.DSPass();
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("trooper")));
    }
    private boolean MayCloak(boolean radiantOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("infiltrator"));
        scn.BoardAsPilot(scn.GetDSCard("infiltrator"), scn.GetDSCard("maul"));
        if (radiantOnTable) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.MOVE);
        return scn.DSActionAvailable("loak");
    }
    @Test
    public void ObiWanInRadiantVIIPreventsOpponentsStarshipsFromCloaking() {
        assertTrue(MayCloak(false));
        assertFalse(MayCloak(true));
    }

    @Test
    public void ObiWanInRadiantVIIPreventsYourTotalAbilityHereFromBeingReduced() {
        var scn = GetScenario();
        scn.StartGame();
        //Darth Maul makes opponent's total ability here 0
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("infiltrator"));
        scn.BoardAsPilot(scn.GetDSCard("infiltrator"), scn.GetDSCard("maul"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ywing"));
        assertEquals(0, scn.GetLSAbilityAtLocation(scn.GetDSStartingLocation()));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(1 + 6, scn.GetLSAbilityAtLocation(scn.GetDSStartingLocation()));
    }
}
