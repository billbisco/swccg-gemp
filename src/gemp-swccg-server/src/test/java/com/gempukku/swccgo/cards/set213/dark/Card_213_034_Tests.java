package com.gempukku.swccgo.cards.set213.dark;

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

/** Crimson Dawn Blaster */
public class Card_213_034_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("speeder", "3_69"); // Snowspeeder
                }},
                new HashMap<>() {{
                    put("card", "213_34"); // Crimson Dawn Blaster
                    put("trooper", "1_194"); // Stormtrooper
                    put("vos", "213_4"); // Dryden Vos
                    put("bast", "1_165"); // Chief Bast
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CrimsonDawnBlasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Crimson Dawn Blaster", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_13);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    private int GetForceUsedToDeploy(boolean leader) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("bast"));
        if (leader)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vos"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("bast")));
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("trooper"), scn.GetDSCard("card")));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void CrimsonDawnBlasterDeploysOnYourWarriorForOneForceOrFreeWithCrimsonDawnLeader() {
        assertEquals(1, GetForceUsedToDeploy(false));
        assertEquals(0, GetForceUsedToDeploy(true));
    }

    private boolean Hits(String target, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetLSCard("luke"), scn.GetLSCard("speeder"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        assertEquals(scn.GetLSCard(target).isHit(), scn.game().getModifiersQuerying().cannotSatisfyAttrition(scn.gameState(), scn.GetLSCard(target)));
        return scn.GetLSCard(target).isHit();
    }

    @Test
    public void CrimsonDawnBlasterHitsCharacterOrVehicleWhichMayNotSatisfyAttritionIfDestinyPlusOneIsMoreThanDefenseValue() {
        assertTrue(Hits("luke", 4));
        assertFalse(Hits("luke", 3));
        assertTrue(Hits("speeder", 4));
        assertFalse(Hits("speeder", 3));
    }
}
