package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_314_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("target", "1_19");
                }},
                new HashMap<>() {{
                    put("saber", "1_314");
                    put("strong", "1_168");
                    put("weak", "1_194");
                    put("unarmed", "1_180");
                }}
        );
    }

    @Test
    public void DarkJediLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("saber").getBlueprint();

        assertEquals("Dark Jedi Lightsaber", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
    }

    @Test
    public void DarkJediLightsaberDeploysForSevenMinusWarriorsAbility() {
        var scn = GetScenario();
        var saber = scn.GetDSCard("saber");
        var strong = scn.GetDSCard("strong");
        var weak = scn.GetDSCard("weak");
        var unarmed = scn.GetDSCard("unarmed");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: only on a warrior
        //test2: 1 Force on ability 6
        scn.MoveCardsToLocation(dsSite, strong, weak, unarmed);
        scn.MoveCardsToDSHand(saber);
        scn.DSActivateForceCheat(8);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(saber);
        assertTrue(scn.DSHasCardChoicesAvailable(strong, weak));
        assertFalse(scn.DSHasCardChoiceAvailable(unarmed)); //test1
        scn.DSChooseCard(strong);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(strong, saber));
        assertEquals(force - (7 - 6), scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void DarkJediLightsaberDeploysForSixOnWarriorOfAbilityOne() {
        var scn = GetScenario();
        var saber = scn.GetDSCard("saber");
        var weak = scn.GetDSCard("weak");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, weak);
        scn.MoveCardsToDSHand(saber);
        scn.DSActivateForceCheat(8);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(saber);
        scn.DSChooseCard(weak);
        scn.PassAllResponses();
        assertEquals(force - (7 - 1), scn.GetDSForcePileCount());
    }

    @Test
    public void DarkJediLightsaberMayAddOneToForceDrainWherePresent() {
        var scn = GetScenario();
        var saber = scn.GetDSCard("saber");
        var strong = scn.GetDSCard("strong");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        //test1: optional, not taken
        //test2: taken
        scn.MoveCardsToLocation(lsSite, strong);
        scn.AttachCardsTo(strong, saber);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(lsSite);
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(saber));
        scn.PassAllResponses();
        assertEquals(1, scn.GetForceDrainTotal()); //test1
        scn.LSPayRemainingForceLossFromReserveDeck();

        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(lsSite);
        scn.LSPass();
        scn.DSUseCardAction(saber);
        scn.PassAllResponses();
        assertEquals(1 + 1, scn.GetForceDrainTotal()); //test2
    }

    @Test
    public void DarkJediLightsaberHitsWhenTotalOfTwoDestinyExceedsDefenseValue() {
        var scn = GetScenario();
        var target = scn.GetLSCard("target");
        var saber = scn.GetDSCard("saber");
        var strong = scn.GetDSCard("strong");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, strong, target);
        scn.AttachCardsTo(strong, saber);
        scn.DSActivateForceCheat(4);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(saber);
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        assertTrue(target.isHit());
        assertEquals(force - (7 - 6), scn.GetDSForcePileCount());
    }

    @Test
    public void DarkJediLightsaberMissesWhenTotalOfTwoDestinyEqualsDefenseValue() {
        var scn = GetScenario();
        var target = scn.GetLSCard("target");
        var saber = scn.GetDSCard("saber");
        var strong = scn.GetDSCard("strong");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, strong, target);
        scn.AttachCardsTo(strong, saber);
        scn.DSActivateForceCheat(4);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(2);
        scn.DSUseCardAction(saber);
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        assertFalse(target.isHit());
        assertEquals(force - (7 - 6), scn.GetDSForcePileCount());
    }

    @Test
    public void DarkJediLightsaberCostsSixForceToFireForWarriorOfAbilityOne() {
        var scn = GetScenario();
        var target = scn.GetLSCard("target");
        var saber = scn.GetDSCard("saber");
        var weak = scn.GetDSCard("weak");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, weak, target);
        scn.AttachCardsTo(weak, saber);
        scn.DSActivateForceCheat(9);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.DrainDSForcePileTo(6);
        assertTrue(scn.DSCardActionAvailable(saber));
        scn.DSUseCardAction(saber);
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
    }
}
