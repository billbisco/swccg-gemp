package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_132_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("farm", "1_132");
                    put("luke", "1_19");
                    put("beru", "1_2");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("blaster", "1_317");
                    put("stormtrooper", "1_194");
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
    public void TatooineLarsMoistureFarmStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("farm").getBlueprint();

        assertEquals("Tatooine: Lars' Moisture Farm", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("farm")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("farm")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FARM);
        }});
    }

    @Test
    public void TatooineLarsMoistureFarmBeruAndLukeDeployForOneLessHereOnly() {
        var scn = GetScenario();
        var farm = scn.GetLSCard("farm");
        var luke = scn.GetLSCard("luke");
        var beru = scn.GetLSCard("beru");
        var trooper = scn.GetLSCard("trooper");
        var elsewhere = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLSHand(luke, beru, trooper);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(10);

        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(beru, farm);
        assertAtLocation(farm, beru);
        assertEquals(force, scn.GetLSForcePileCount());

        scn.DSPass();
        scn.LSDeployCardAndPassResponses(trooper, farm);
        assertEquals(force - 1, scn.GetLSForcePileCount());

        scn.DSPass();
        scn.LSDeployCardAndPassResponses(luke, farm);
        assertAtLocation(farm, luke);
        assertEquals(force - 1 - (scn.GetDeployCost(luke) - 1), scn.GetLSForcePileCount());
    }

    @Test
    public void TatooineLarsMoistureFarmLukeDeploysAtNormalCostElsewhere() {
        var scn = GetScenario();
        var farm = scn.GetLSCard("farm");
        var luke = scn.GetLSCard("luke");
        var elsewhere = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLSHand(luke);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(10);

        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(luke, elsewhere);
        assertAtLocation(elsewhere, luke);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void TatooineLarsMoistureFarmAddsOneToEachDarkSideWeaponDestinyDrawHere() {
        var scn = GetScenario();
        var farm = scn.GetLSCard("farm");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, luke, vader);
        scn.AttachCardsTo(vader, saber);
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(farm);
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(2);
        scn.DSUseCardAction(saber);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        // 1 + 2 is not enough against defense value 4; with 1 added to each draw it is
        assertTrue(luke.isHit());
    }

    @Test
    public void TatooineLarsMoistureFarmAddsNothingToDarkSideWeaponDestinyElsewhere() {
        var scn = GetScenario();
        var farm = scn.GetLSCard("farm");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var elsewhere = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(elsewhere, luke, vader);
        scn.AttachCardsTo(vader, saber);
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(elsewhere);
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(2);
        scn.DSUseCardAction(saber);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertFalse(luke.isHit());
    }
}
