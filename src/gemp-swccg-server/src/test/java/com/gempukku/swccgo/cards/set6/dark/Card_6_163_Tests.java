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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** Jabba's Palace: Droid Workshop */
public class Card_6_163_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28"); // Rebel Trooper
                    put("lin", "1_18"); // LIN-V8K (Elleyein-Veeatekay)
                }},
                new HashMap<>() {{
                    put("card", "6_163"); // Jabba's Palace: Droid Workshop
                    put("fivedesix", "1_163"); // 5D6-RA-7 (Fivedesix)
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JabbasPalaceDroidWorkshopStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Jabba's Palace: Droid Workshop", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JABBAS_PALACE_SITE);
        }});
        assertEquals(0, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
    }

    private int GetForceUsedToDeploy(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl site) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(card, site);
        assertAtLocation(site, card);
        return force - scn.GetDSForcePileCount();
    }

    @Test

    public void JabbasPalaceDroidWorkshopDarkSideDroidsDeployMinusOneHere() {

        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("fivedesix"), scn.GetDSCard("trooper"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(4 - 1, GetForceUsedToDeploy(scn, scn.GetDSCard("fivedesix"), scn.GetDSCard("card")));
        scn.LSPass();
        assertEquals(1, GetForceUsedToDeploy(scn, scn.GetDSCard("trooper"), scn.GetDSCard("card")));
    }

    @Test
    public void JabbasPalaceDroidWorkshopDarkSideDroidsDeployAtNormalCostElsewhere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("fivedesix"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(4, GetForceUsedToDeploy(scn, scn.GetDSCard("fivedesix"), scn.GetDSStartingLocation()));
    }

    @Test
    public void JabbasPalaceDroidWorkshopLightSideForceDrainPlusOneHereIfItControlsWithDroidHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("rebel"));
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("card"), scn.LS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("lin"));
        assertEquals(1 + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("card"), scn.LS), scn.epsilon);
    }
}
