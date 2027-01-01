package com.gempukku.swccgo.cards.set9.dark;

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
import static org.junit.Assert.assertTrue;

/** Death Star II: Reactor Core */
public class Card_9_146_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("xwing2", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("core", "9_146"); // Death Star II: Reactor Core
                    put("capacitors", "9_143"); // Death Star II: Capacitors
                    put("shaft", "9_144"); // Death Star II: Coolant Shaft
                    put("ds2", "9_142"); // Death Star II
                    put("endor", "8_157"); // Endor
                    put("epic", "9_135"); // That Thing's Operational
                    put("rumors", "8_127"); // Ominous Rumors
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DeathStarIIReactorCoreStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("core").getBlueprint();

        assertEquals("Death Star II: Reactor Core", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SECTOR, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.DARK_FORCE);
            add(Icon.MOBILE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DeathStarIIReactorCoreDeploysOnlyIfCapacitorsOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("ds2"));
        scn.MoveLocationToTable(scn.GetDSCard("shaft"));
        scn.MoveCardsToDSHand(scn.GetDSCard("core"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("core")));
        scn.SkipToLSTurn();
        scn.MoveLocationToTable(scn.GetDSCard("capacitors"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployLocation(scn.GetDSCard("core"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("core"));
    }
    private VirtualTableScenario GetCoreOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("ds2"));
        scn.MoveLocationToTable(scn.GetDSCard("shaft"));
        scn.MoveLocationToTable(scn.GetDSCard("capacitors"));
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        return scn;
    }
    @Test
    public void DeathStarIIReactorCoreDeploysThatThingsOperationalFromReserveDeck() {
        var scn = GetCoreOnTable();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("epic"));
        scn.DSUseCardAction(scn.GetDSCard("core"), "That Thing's Operational");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("epic"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("core"), scn.GetDSCard("epic")));
    }
    @Test
    public void DeathStarIIReactorCoreSuspendsOminousRumors() {
        var scn = GetCoreOnTable();
        scn.AttachCardsTo(scn.GetDSCard("endor"), scn.GetDSCard("rumors"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetDSCard("rumors").isSuspended());
    }
}
