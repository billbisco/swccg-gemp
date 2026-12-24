package com.gempukku.swccgo.cards.set1.light;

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

public class Card_1_155_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("saber", "1_155");
                    put("strong", "9_24");
                    put("weak", "1_28");
                    put("unarmed", "2_19");
                }},
                new HashMap<>() {{
                    put("target", "1_168");
                }}
        );
    }

    @Test
    public void JediLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("saber").getBlueprint();

        assertEquals("Jedi Lightsaber", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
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
    public void JediLightsaberDeploysForSevenMinusWarriorsAbility() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");
        var strong = scn.GetLSCard("strong");
        var weak = scn.GetLSCard("weak");
        var unarmed = scn.GetLSCard("unarmed");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: only on a warrior
        //test2: 1 Force on ability 6
        scn.MoveCardsToLocation(dsSite, strong, weak, unarmed);
        scn.MoveCardsToLSHand(saber);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(saber);
        assertTrue(scn.LSHasCardChoicesAvailable(strong, weak));
        assertFalse(scn.LSHasCardChoiceAvailable(unarmed)); //test1
        scn.LSChooseCard(strong);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(strong, saber));
        assertEquals(force - (7 - 6), scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void JediLightsaberDeploysForSixOnWarriorOfAbilityOne() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");
        var weak = scn.GetLSCard("weak");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, weak);
        scn.MoveCardsToLSHand(saber);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(saber);
        scn.LSChooseCard(weak);
        scn.PassAllResponses();
        assertEquals(force - (7 - 1), scn.GetLSForcePileCount());
    }

    @Test
    public void JediLightsaberMayAddOneToForceDrainWherePresent() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");
        var strong = scn.GetLSCard("strong");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: optional, not taken
        //test2: taken
        scn.MoveCardsToLocation(dsSite, strong);
        scn.AttachCardsTo(strong, saber);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dsSite);
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(saber));
        scn.PassAllResponses();
        assertEquals(1, scn.GetForceDrainTotal()); //test1
        scn.DSPayRemainingForceLossFromReserveDeck();

        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dsSite);
        scn.DSPass();
        scn.LSUseCardAction(saber);
        scn.PassAllResponses();
        assertEquals(1 + 1, scn.GetForceDrainTotal()); //test2
    }

    @Test
    public void JediLightsaberHitsWhenTotalOfTwoDestinyExceedsDefenseValue() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");
        var strong = scn.GetLSCard("strong");
        var target = scn.GetDSCard("target");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, strong, target);
        scn.AttachCardsTo(strong, saber);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(saber);
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        assertTrue(target.isHit());
        assertEquals(force - (7 - 6), scn.GetLSForcePileCount());
    }

    @Test
    public void JediLightsaberMissesWhenTotalOfTwoDestinyEqualsDefenseValue() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");
        var strong = scn.GetLSCard("strong");
        var target = scn.GetDSCard("target");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, strong, target);
        scn.AttachCardsTo(strong, saber);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(saber);
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        assertFalse(target.isHit());
        assertEquals(force - (7 - 6), scn.GetLSForcePileCount());
    }

    @Test
    public void JediLightsaberCostsSixForceToFireForWarriorOfAbilityOne() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");
        var weak = scn.GetLSCard("weak");
        var target = scn.GetDSCard("target");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, weak, target);
        scn.AttachCardsTo(weak, saber);
        scn.LSActivateForceCheat(9);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.DrainLSForcePileTo(6);
        assertTrue(scn.LSCardActionAvailable(saber));
        scn.LSUseCardAction(saber);
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSForcePileCount());
    }
}
