package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_1_271_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21");
                    put("saber", "1_157");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("circle", "1_271");
                    put("vader", "1_168");
                    put("vsaber", "1_324");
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
    public void TheCircleIsNowCompleteStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("circle").getBlueprint();

        assertEquals("The Circle Is Now Complete", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private int duel(VirtualTableScenario scn, boolean obiWanHasLightsaber) {
        var circle = scn.GetDSCard("circle");
        var vader = scn.GetDSCard("vader");
        var obiwan = scn.GetLSCard("obiwan");
        var saber = scn.GetLSCard("saber");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, obiwan);
        if (obiWanHasLightsaber) {
            scn.AttachCardsTo(obiwan, saber);
        }
        scn.MoveCardsToDSHand(circle);
        scn.SkipToDSTurn(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(circle);
        scn.DSChooseCard(obiwan);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void TheCircleIsNowCompletePlacesLowerPowerOutOfPlayForOneForce() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var circle = scn.GetDSCard("circle");
        var obiwan = scn.GetLSCard("obiwan");

        //Vader 6, Obi-Wan 5
        assertEquals(1, duel(scn, false));
        assertInZone(Zone.OUT_OF_PLAY, obiwan);
        assertAtLocation(scn.GetDSStartingLocation(), vader);
        assertInZone(Zone.LOST_PILE, circle);
    }

    @Test
    public void TheCircleIsNowCompleteAddsTwoForLightsaber() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var obiwan = scn.GetLSCard("obiwan");

        //Vader 6, Obi-Wan 5 + 2
        duel(scn, true);
        assertInZone(Zone.OUT_OF_PLAY, vader);
        assertAtLocation(scn.GetDSStartingLocation(), obiwan);
    }

    @Test
    public void TheCircleIsNowCompleteNeedsObiWanPresentWithVader() {
        var scn = GetScenario();
        var circle = scn.GetDSCard("circle");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, luke);
        scn.MoveCardsToDSHand(circle);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(circle));
    }
}
