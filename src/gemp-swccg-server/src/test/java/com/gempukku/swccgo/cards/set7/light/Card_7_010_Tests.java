package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Clak'dor VII Operative */
public class Card_7_010_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_10"); // Clak'dor VII Operative
                    put("city", "7_125"); // Spaceport City
                    put("street", "7_127"); // Spaceport Street
                    put("xwing", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                    put("figrin", "1_9"); // Figrin D'an
                    put("clakdor", "2_60"); // Clak'dor VII
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ClakdorVIIOperativeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Clak'dor VII Operative", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.OPERATIVE);
        }});
    }

    /** Is the card offered in the pending Light Side choice from a card pile, and may it be chosen? */
    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    /** The Clak'dor VII system and Spaceport City on Clak'dor VII are on table. */
    private VirtualTableScenario GetClakdorVIIScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("clakdor"));
        PlaceOnClakdorVII(scn, scn.GetLSCard("city"));
        return scn;
    }

    private void PlaceOnClakdorVII(VirtualTableScenario scn, PhysicalCardImpl site) {
        for (var placement : scn.gameState().getLocationPlacement(scn.game(), site, null, null)) {
            if (Title.Clakdor_VII.equals(placement.getParentSystem())) {
                scn.MoveLocationToTable(site, placement);
                break;
            }
        }
        assertInZone(Zone.LOCATIONS, site);
        assertEquals(Title.Clakdor_VII, site.getPartOfSystem());
    }

    @Test
    public void ClakdorVIIOperativeIsForfeitPlusOneOnlyWhileAtAClakdorVIISite() {
        var scn = GetClakdorVIIScenario();
        var operative = scn.GetLSCard("card");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), operative);
        assertEquals(3, scn.GetForfeit(operative));
        scn.MoveCardsToLocation(scn.GetLSCard("city"), operative);
        assertEquals(3 + 1, scn.GetForfeit(operative));
        assertEquals(1, scn.GetPower(operative));
    }

    @Test
    public void ClakdorVIIOperativeIsPowerPlusOneOnlyIfYourMusicianIsOnClakdorVII() {
        var scn = GetClakdorVIIScenario();
        var operative = scn.GetLSCard("card");
        PlaceOnClakdorVII(scn, scn.GetLSCard("street"));
        scn.MoveCardsToLocation(scn.GetLSCard("city"), operative);
        scn.MoveCardsToLocation(scn.GetLSCard("street"), scn.GetLSCard("luke"), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("figrin"));
        assertEquals(1, scn.GetPower(operative));
        scn.MoveCardsToLocation(scn.GetLSCard("street"), scn.GetLSCard("figrin"));
        assertEquals(1 + 1, scn.GetPower(operative));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), operative);
        assertEquals(1, scn.GetPower(operative));
    }

    /** The Force drain at Spaceport City by Luke, with or without the operative there. */
    private int GetForceDrain(boolean withOperative) {
        var scn = GetClakdorVIIScenario();
        var city = scn.GetLSCard("city");
        scn.MoveCardsToLocation(city, scn.GetLSCard("luke"));
        if (withOperative)
            scn.MoveCardsToLocation(city, scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(city);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void ClakdorVIIOperativeAddsOneToYourForceDrainsAtHisClakdorVIISite() {
        assertEquals(1, GetForceDrain(false));
        assertEquals(1 + 1, GetForceDrain(true));
    }

    @Test
    public void ClakdorVIIOperativeDoesNotAddToForceDrainsAtOtherClakdorVIISites() {
        var scn = GetClakdorVIIScenario();
        PlaceOnClakdorVII(scn, scn.GetLSCard("street"));
        scn.MoveCardsToLocation(scn.GetLSCard("city"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSCard("street"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSCard("city"));
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void ClakdorVIIOperativeDeploysOneSiteToClakdorVIIFromReserveDeckOncePerDeployPhase() {
        var scn = GetClakdorVIIScenario();
        var operative = scn.GetLSCard("card");
        var street = scn.GetLSCard("street");
        scn.MoveCardsToLocation(scn.GetLSCard("city"), operative);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(operative));
        scn.MoveCardsToTopOfLSReserveDeck(street, scn.GetLSCard("xwing"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(operative);
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, street));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("xwing")));
        scn.LSChooseCard(street);
        scn.PassAllResponses();
        scn.LSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, street);
        assertEquals(Title.Clakdor_VII, street.getPartOfSystem());
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(operative));
    }

    @Test
    public void ClakdorVIIOperativeDeploysNoSiteInOpponentsDeployPhaseOrWhenNotAtAClakdorVIISite() {
        var scn = GetClakdorVIIScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("city"), scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
