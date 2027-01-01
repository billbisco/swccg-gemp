package com.gempukku.swccgo.cards.set1.light;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_154_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pistol", "1_154");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("jawa", "1_12");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("bossk", "4_92");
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
    public void HansHeavyBlasterPistolStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("pistol").getBlueprint();

        assertEquals("Han's Heavy Blaster Pistol", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    private float Forfeit(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getForfeit(scn.gameState(), card);
    }

    private int forceUsedToDeployOn(VirtualTableScenario scn, PhysicalCardImpl warrior) {
        var pistol = scn.GetLSCard("pistol");
        var jawa = scn.GetLSCard("jawa");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), warrior, jawa);
        scn.MoveCardsToLSHand(pistol);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(pistol);
        assertTrue(scn.LSHasCardChoiceNotAvailable(jawa));
        scn.LSChooseCard(warrior);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(warrior, pistol));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void HansHeavyBlasterPistolDeploysOnHanForOneOrOtherWarriorForThree() {
        var scn = GetScenario();
        assertEquals(1, forceUsedToDeployOn(scn, scn.GetLSCard("han")));
        var scn2 = GetScenario();
        assertEquals(3, forceUsedToDeployOn(scn2, scn2.GetLSCard("luke")));
    }

    private PhysicalCardImpl fireAtBossk(VirtualTableScenario scn, PhysicalCardImpl shooter, int destiny) {
        var pistol = scn.GetLSCard("pistol");
        var bossk = scn.GetDSCard("bossk");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, shooter, bossk);
        scn.AttachCardsTo(shooter, pistol);
        scn.LSActivateForceCheat(2);
        scn.StartBattleAndSkipToWeaponsSegment(site);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(pistol, "Fire");
        scn.LSChooseCard(bossk);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        return bossk;
    }

    @Test
    public void HansHeavyBlasterPistolHitsWhenDestinyPlusOneExceedsDefenseValue() {
        var scn = GetScenario();
        //Bossk's ability is 2
        assertFalse(fireAtBossk(scn, scn.GetLSCard("han"), 1).isHit());
        var scn2 = GetScenario();
        assertTrue(fireAtBossk(scn2, scn2.GetLSCard("han"), 2).isHit());
    }

    @Test
    public void HansHeavyBlasterPistolMakesTargetForfeitZeroOnlyIfHitByHan() {
        var scn = GetScenario();
        assertEquals(0, Forfeit(scn, fireAtBossk(scn, scn.GetLSCard("han"), 5)), scn.epsilon);
        var scn2 = GetScenario();
        assertEquals(3, Forfeit(scn2, fireAtBossk(scn2, scn2.GetLSCard("luke"), 5)), scn2.epsilon);
    }
}
