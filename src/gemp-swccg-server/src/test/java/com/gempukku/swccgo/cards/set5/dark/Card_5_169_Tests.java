package com.gempukku.swccgo.cards.set5.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** Cloud City: East Platform (Docking Bay) */
public class Card_5_169_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("other", "1_291"); // Tatooine: Docking Bay 94
                    put("card", "5_169"); // Cloud City: East Platform (Docking Bay)
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EastPlatformStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Cloud City: East Platform (Docking Bay)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
    }

    @Test
    public void EastPlatformLightSideTransitFromHereRequiresTwoForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("other"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("rebel"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetDSCard("card"), "Docking bay transit");
        scn.LSChooseCard(scn.GetDSCard("other"));
        scn.LSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("other"), scn.GetLSCard("rebel"));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void EastPlatformDarkSideTransitFromHereRequiresOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("other"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("trooper"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Docking bay transit");
        scn.DSChooseCard(scn.GetDSCard("other"));
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("other"), scn.GetDSCard("trooper"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }
}
