package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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

/** Jakku: Landing Site */
public class Card_204_052_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "204_52"); // Jakku Landing Site
                    put("phasma", "204_38"); // Phasma
                    put("trooper", "1_194"); // Stormtrooper
                    put("market", "221_23"); // Jakku: Niima Marketplace
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JakkuLandingSiteStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Jakku: Landing Site", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EPISODE_VII);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_4);
        }});
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetDeployPhase(String character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard(character));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("market"));
        return scn;
    }

    @Test
    public void JakkuLandingSiteOncePerTurnMayDeployJakkuBattlegroundIfYourFirstOrderCharacterHere() {
        var scn = GetDeployPhase("phasma");
        scn.DSUseCardAction(scn.GetDSCard("card"), "Deploy a Jakku battleground");
        scn.DSChooseCard(scn.GetDSCard("market"));
        scn.DSDecided(0); //either side
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("market"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn = GetDeployPhase("trooper");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
