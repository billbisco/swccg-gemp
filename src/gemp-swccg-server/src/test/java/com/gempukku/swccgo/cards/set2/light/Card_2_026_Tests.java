package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tube", "2_26");
                    put("crawler", "1_150");
                    put("driver", "1_12");
                }},
                new HashMap<>() {{
                    put("victim", "1_194");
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
    public void MagneticSuctionTubeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tube").getBlueprint();

        assertEquals("Magnetic Suction Tube", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Use(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("crawler"), scn.GetDSCard("victim"));
        scn.BoardAsPilot(scn.GetLSCard("crawler"), scn.GetLSCard("driver"));
        scn.AttachCardsTo(scn.GetLSCard("crawler"), scn.GetLSCard("tube"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("tube"));
        if (scn.LSHasCardChoiceAvailable(scn.GetDSCard("victim")))
            scn.LSChooseCard(scn.GetDSCard("victim"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void MagneticSuctionTubePlacesCharacterInOwnersUsedPileWhenDestinyIsGreaterThanAbility() {
        var scn = Use(2);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("victim"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("tube")));
    }

    @Test
    public void MagneticSuctionTubeDoesNothingWhenDestinyEqualsAbilityAndIsUsedOncePerControlPhase() {
        var scn = Use(1);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("victim"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("tube")));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("tube")));
    }

    @Test
    public void MagneticSuctionTubeDeploysOnlyOnYourSandcrawler() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("crawler"), scn.GetLSCard("driver"));
        scn.MoveCardsToLSHand(scn.GetLSCard("tube"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("tube"));
        if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("crawler")))
            scn.LSChooseCard(scn.GetLSCard("crawler"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("crawler"), scn.GetLSCard("tube")));
    }
}
