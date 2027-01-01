package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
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

public class Card_3_074_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cannon", "3_74");
                    put("speeder", "3_69");
                    put("landspeeder", "1_149");
                }},
                new HashMap<>() {{
                    put("ponda", "1_171");
                    put("evazan", "1_172");
                    put("walker", "3_155");
                    put("vader", "1_168");
                }}
        );
    }

    @Test
    public void DualLaserCannonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("cannon").getBlueprint();

        assertEquals("Dual Laser Cannon", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LASER_CANNON);
        }});
        assertEquals(CardSubtype.VEHICLE, card.getCardSubtype());
    }

    @Test
    public void DualLaserCannonDeploysOnYourT47ForTwoForce() {
        var scn = GetScenario();
        var cannon = scn.GetLSCard("cannon");
        var speeder = scn.GetLSCard("speeder");
        var landspeeder = scn.GetLSCard("landspeeder");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, speeder, landspeeder);
        scn.MoveCardsToLSHand(cannon);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(cannon);
        assertTrue(scn.LSHasCardChoiceAvailable(speeder));
        assertFalse(scn.LSHasCardChoiceAvailable(landspeeder));
        scn.LSChooseCard(speeder);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(speeder, cannon));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void DualLaserCannonSubtractsOneAgainstCharacterAndMissesOnATie() {
        var scn = GetScenario();
        var cannon = scn.GetLSCard("cannon");
        var speeder = scn.GetLSCard("speeder");
        var evazan = scn.GetDSCard("evazan");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, speeder, evazan);
        scn.AttachCardsTo(speeder, cannon);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(cannon);
        scn.LSChooseCard(evazan);
        scn.PassAllResponses();
        assertFalse(evazan.isHit());
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void DualLaserCannonHitsCharacterWhenDestinyMinusOneExceedsDefenseValue() {
        var scn = GetScenario();
        var cannon = scn.GetLSCard("cannon");
        var speeder = scn.GetLSCard("speeder");
        var evazan = scn.GetDSCard("evazan");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, speeder, evazan);
        scn.AttachCardsTo(speeder, cannon);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(cannon);
        scn.LSChooseCard(evazan);
        scn.PassAllResponses();
        assertTrue(evazan.isHit());
    }

    @Test
    public void DualLaserCannonAddsTwoAgainstVehicleAndHits() {
        var scn = GetScenario();
        var cannon = scn.GetLSCard("cannon");
        var speeder = scn.GetLSCard("speeder");
        var walker = scn.GetDSCard("walker");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, speeder, walker);
        scn.AttachCardsTo(speeder, cannon);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(cannon);
        scn.LSChooseCard(walker);
        scn.PassAllResponses();
        assertTrue(walker.isHit());
    }

    @Test
    public void DualLaserCannonMissesVehicleWhenDestinyPlusTwoEqualsDefenseValue() {
        var scn = GetScenario();
        var cannon = scn.GetLSCard("cannon");
        var speeder = scn.GetLSCard("speeder");
        var walker = scn.GetDSCard("walker");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, speeder, walker);
        scn.AttachCardsTo(speeder, cannon);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(cannon);
        scn.LSChooseCard(walker);
        scn.PassAllResponses();
        assertFalse(walker.isHit());
    }
}
