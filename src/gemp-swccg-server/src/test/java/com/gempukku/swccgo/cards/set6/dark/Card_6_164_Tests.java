package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Jabba's Palace: Dungeon */
public class Card_6_164_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("luke", "1_19"); // Luke Skywalker
                    put("lost", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "6_164"); // Jabba's Palace: Dungeon
                    put("boba", "5_91"); // Boba Fett
                    put("fodder1", "1_194"); // Stormtrooper
                    put("fodder2", "1_194"); // Stormtrooper
                    put("fodder3", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JabbasPalaceDungeonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Jabba's Palace: Dungeon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JABBAS_PALACE_SITE);
            add(Keyword.PRISON);
        }});
    }
    /** Boba Fett delivers captive Han to the Dungeon with three cards in Dark Side's Lost Pile. */
    private VirtualTableScenario GetDelivered() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("boba"), scn.GetLSCard("han"));
        scn.CaptureCardWith(scn.GetDSCard("boba"), scn.GetLSCard("han"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("fodder1"), scn.GetDSCard("fodder2"), scn.GetDSCard("fodder3"));
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSUseCardAction(scn.GetDSCard("boba"), "eliver");
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("han").isImprisoned());
        return scn;
    }

    @Test
    public void JabbasPalaceDungeonRetrievesTwoForceWhenBountyHunterDeliversCaptive() {
        var scn = GetDelivered();
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void JabbasPalaceDungeonLetsLightSideReleaseImprisonedCaptiveForThreeForceWhenControlling() {
        var scn = GetDelivered();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("boba"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetDSCard("card"), "Release an imprisoned captive");
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("han").isCaptive());
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void JabbasPalaceDungeonDoesNotLetLightSideReleaseCaptiveWithoutControl() {
        var scn = GetDelivered();
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        assertFalse(scn.LSCardActionAvailable(scn.GetDSCard("card"), "Release"));
    }
}
