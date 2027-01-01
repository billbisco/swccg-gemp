package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Surprise Counter Assault */
public class Card_8_060_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_60"); // Surprise Counter Assault
                    put("spear", "8_12"); // Ewok Spearman
                    put("scout", "8_13"); // Ewok Tribesman
                    put("wicket", "8_32"); // Wicket
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("counter", "1_238"); // Counter Assault
                    put("vader", "1_168"); // Darth Vader
                    put("atst", "8_171"); // Tempest Scout
                    put("trooper", "1_194"); // Stormtrooper
                    put("forest", "8_161"); // Endor: Dark Forest
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SurpriseCounterAssaultStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Surprise Counter Assault", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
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

    /** Dark has just initiated a Force drain at the given site; Light has the Interrupt and the given amount of Force. */
    private VirtualTableScenario GetForceDrain(String site, int force) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        var location = site.equals("marketplace") ? scn.GetDSStartingLocation() : scn.GetDSCard(site);
        scn.MoveCardsToLocation(location, scn.GetDSCard("vader"), scn.GetDSCard("atst"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("spear"), scn.GetLSCard("scout"), scn.GetLSCard("wicket"));
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(location);
        return scn;
    }

    /** The drain is canceled and two non-unique Ewoks deploy from Reserve Deck; Dark is asked about escaping. */
    private VirtualTableScenario GetEwoksDeployed() {
        var scn = GetForceDrain("forest", 4);

        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertFalse(LSMayChoose(scn, scn.GetLSCard("wicket")));
        scn.ChooseCardBPFromSelection(scn.LS, scn.GetLSCard("spear"));
        scn.PassAllResponses();
        scn.ChooseCardBPFromSelection(scn.LS, scn.GetLSCard("scout"));
        scn.PassAllResponses();
        scn.DSExpectDecision("'escape'");
        assertAtLocation(scn.GetDSCard("forest"), scn.GetLSCard("spear"), scn.GetLSCard("scout"));
        assertEquals(0, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void SurpriseCounterAssaultCancelsForceDrainAndDeploysNonUniqueEwoksFromReserveDeckForFree() {
        var scn = GetEwoksDeployed();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertAtLocation(scn.GetDSCard("forest"), scn.GetDSCard("vader"), scn.GetDSCard("atst"));
        assertEquals(1, scn.GetLSLostPileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void SurpriseCounterAssaultLetsDarkCharactersAndVehiclesAtThatSiteEscapeToUsedPile() {
        var scn = GetEwoksDeployed();
        scn.DSChooseYes();
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("vader"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("atst"));
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper"));
        assertAtLocation(scn.GetDSCard("forest"), scn.GetLSCard("spear"), scn.GetLSCard("scout"));
    }

    @Test
    public void SurpriseCounterAssaultRequiresFourForce() {
        var scn = GetForceDrain("forest", 3);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void SurpriseCounterAssaultRequiresForceDrainAtExteriorEndorSite() {
        var scn = GetForceDrain("marketplace", 4);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void SurpriseCounterAssaultCancelsCounterAssault() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("counter"));
        scn.DSActivateForceCheat(1);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        scn.DSPlayCard(scn.GetDSCard("counter"));
        scn.PassForceUseResponses();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("counter"), scn.GetLSCard("card"));
        scn.DSExpectDecision("Choose Force to lose");
    }
}
