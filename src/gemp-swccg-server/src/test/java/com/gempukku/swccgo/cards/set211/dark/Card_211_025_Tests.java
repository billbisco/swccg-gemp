package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

/** Dark Jedi Lightsaber */
public class Card_211_025_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("card", "211_25");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("guard", "1_194");
                    put("grievous", "203_27");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DarkJediLightsaberVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dark Jedi Lightsaber", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
    }

    @Test
    public void DarkJediLightsaberVDeploysOnGrievousOrWarriorOfAbilityOverFour() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"), scn.GetDSCard("guard"), scn.GetDSCard("grievous"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("vader"), scn.GetDSCard("grievous")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("tarkin"), scn.GetDSCard("guard")));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("vader"), scn.GetDSCard("card")));
    }

    @Test
    public void DarkJediLightsaberVMayAddOneToForceDrainWherePresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        for (int i = 0; i < 40 && !(scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSCardActionAvailable(scn.GetDSCard("card"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(1 + 1, scn.GetForceDrainTotal());
    }

    /** Vader swings at Luke (defense value 4) for free with these destinies. */
    private VirtualTableScenario GetShot(int first, int second) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetLSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(second);
        scn.PrepareDSDestiny(first);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void DarkJediLightsaberVHitsWhenTwoDestinyExceedDefenseValueAndTargetMayNotSatisfyAttrition() {
        var scn = GetShot(3, 2);
        assertTrue(scn.GetLSCard("luke").isHit());
        assertTrue(scn.game().getModifiersQuerying().cannotSatisfyAttrition(scn.game().getGameState(), scn.GetLSCard("luke")));
        assertFalse(GetShot(2, 2).GetLSCard("luke").isHit());
    }
}
