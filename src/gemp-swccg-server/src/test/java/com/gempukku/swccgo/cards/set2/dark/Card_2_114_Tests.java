package com.gempukku.swccgo.cards.set2.dark;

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

public class Card_2_114_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("victim", "1_28");
                    put("vader", "1_19");
                }},
                new HashMap<>() {{
                    put("tube", "2_114");
                    put("crawler", "1_309");
                    put("driver", "1_182");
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
        var card = scn.GetDSCard("tube").getBlueprint();

        assertEquals("Magnetic Suction Tube", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("crawler"), scn.GetLSCard("victim"));
        scn.BoardAsPilot(scn.GetDSCard("crawler"), scn.GetDSCard("driver"));
        scn.AttachCardsTo(scn.GetDSCard("crawler"), scn.GetDSCard("tube"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("tube"));
        if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("victim")))
            scn.DSChooseCard(scn.GetLSCard("victim"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void MagneticSuctionTubePlacesCharacterInOwnersUsedPileWhenDestinyIsGreaterThanAbility() {
        var scn = Use(2);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("victim"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("tube")));
    }

    @Test
    public void MagneticSuctionTubeDoesNothingWhenDestinyEqualsAbilityAndIsUsedOncePerControlPhase() {
        var scn = Use(1);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("victim"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("tube")));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("tube")));
    }

    @Test
    public void MagneticSuctionTubeDeploysOnlyOnYourSandcrawler() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("crawler"), scn.GetDSCard("driver"));
        scn.MoveCardsToDSHand(scn.GetDSCard("tube"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("tube"));
        if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("crawler")))
            scn.DSChooseCard(scn.GetDSCard("crawler"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("crawler"), scn.GetDSCard("tube")));
    }
}
