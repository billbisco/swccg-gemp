package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_209_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("vanee", "209_40");
                    put("theatre", "4_161");
                    put("saber", "1_324");
                    put("stormtrooper", "1_194");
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
    public void VaneeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("vanee").getBlueprint();

        assertEquals("Vanee", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_9);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private int DeployCost(boolean toHolotheatre) {
        var scn = GetScenario();
        var vanee = scn.GetDSCard("vanee");
        var theatre = scn.GetDSCard("theatre");
        scn.StartGame();
        scn.MoveLocationToTable(theatre);
        scn.MoveCardsToDSHand(vanee);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(vanee, toHolotheatre ? theatre : scn.GetDSStartingLocation());
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void VaneeDeploysForTwoLessToHolotheatre() {
        assertEquals(2, DeployCost(true));
        assertEquals(4, DeployCost(false));
    }

    @Test
    public void VaneeActivatesOneForceOncePerTurn() {
        var scn = GetScenario();
        var vanee = scn.GetDSCard("vanee");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, vanee);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(vanee, "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(vanee, "Activate 1 Force"));
    }

    @Test
    public void VaneeTakesCardWithVaderInTitleIntoHandOncePerGame() {
        var scn = GetScenario();
        var vanee = scn.GetDSCard("vanee");
        var saber = scn.GetDSCard("saber");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, vanee);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(saber, stormtrooper);
        scn.DSUseCardAction(vanee, "Vader");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(saber);
        scn.PassAllResponses();
        assertInHand(saber);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(vanee, "Vader"));
    }
}
