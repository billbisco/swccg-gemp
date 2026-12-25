package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Luke Seeker */
public class Card_1_321_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pilot", "1_27"); // Rebel Pilot
                    put("zev", "3_27"); // Zev Senesca
                    put("dodonna", "1_10"); // General Dodonna
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("card", "1_321"); // Luke Seeker
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LukeSeekerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Luke Seeker", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.AUTOMATED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SEEKER);
        }});
    }

    @Test
    public void LukeSeekerDeploysForOneForceToUnoccupiedSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    /** The Seeker is at Marketplace when the given characters arrive. */
    private VirtualTableScenario GetSeeker(String... characters) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToOpponentLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        for (String character : characters) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(character));
        scn.DSPass();
        scn.LSPass();
        return scn;
    }

    @Test
    public void LukeSeekerMakesOnePilotOfLowAbilityLostAlongWithItself() {
        var scn = GetSeeker("zev", "dodonna");
        scn.DSChooseCard(scn.GetLSCard("zev"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("zev"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("dodonna"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void LukeSeekerIgnoresPilotOfAbilityThree() {
        var scn = GetSeeker("han");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"), scn.GetDSCard("card"));
    }
}
