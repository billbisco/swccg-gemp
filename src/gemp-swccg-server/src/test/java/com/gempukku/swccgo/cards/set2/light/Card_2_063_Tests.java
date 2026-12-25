package com.gempukku.swccgo.cards.set2.light;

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
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Dejarik Hologameboard */
public class Card_2_063_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_63"); // Dejarik Hologameboard
                    put("savrip", "1_55"); // Mantellian Savrip
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("holotable", "2_145"); // Imperial Holotable
                    put("strider", "1_254"); // Kintan Strider
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DejarikHologameboardStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Dejarik Hologameboard", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.A_NEW_HOPE);
        }});
        assertEquals(List.of(1, 2), List.of(card.getIconCount(Icon.DARK_FORCE), card.getIconCount(Icon.LIGHT_FORCE)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.HOLOSITE);
        }});
    }

    @Test
    public void DejarikHologameboardConvertsImperialHolotable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("holotable"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployLocation(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("card"));
        assertInZone(Zone.CONVERTED_LOCATIONS, scn.GetDSCard("holotable"));
    }

    @Test
    public void DejarikHologameboardLetsDejarikDeployHereForItsDestinyNumber() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("savrip"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(8);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("savrip"));
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("card"), scn.GetLSCard("savrip"));
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertEquals(3, scn.GetPower(scn.GetLSCard("savrip")));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("savrip")));
    }

    @Test
    public void DejarikHologameboardKeepsCharactersFromDeployingHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(8);
        scn.LSDeployCard(scn.GetLSCard("luke"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void DejarikHologameboardLetsDejariksBattleHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("strider"));
        scn.MoveCardsToLSHand(scn.GetLSCard("savrip"));
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("strider"));
        scn.DSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.SkipToLSTurn();
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("savrip"));
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("card"));
        assertEquals(3, scn.GetLSTotalPower());
        assertEquals(3, scn.GetDSTotalPower());
    }
}
