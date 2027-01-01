package com.gempukku.swccgo.cards.set1.dark;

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

public class Card_1_284_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("detention", "1_284");
                    put("trooper", "1_194");
                    put("dsBlaster", "1_317");
                    put("p59", "12_114");
                }},
                20,
                20,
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
    public void DeathStarDetentionBlockCorridorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("detention").getBlueprint();

        assertEquals("Death Star: Detention Block Corridor", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.PRISON);
        }});
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(0, card.getIconCount(Icon.LIGHT_FORCE));
    }

    @Test
    public void DeathStarDetentionBlockCorridorAddsOneToLightSidesForceDrainIfControlled() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var detention = scn.GetDSCard("detention");

        scn.StartGame();
        scn.MoveLocationToTable(detention);
        scn.MoveCardsToLocation(detention, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(detention);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        assertEquals(1 + 1, scn.GetForceDrainTotal());
    }

    private boolean HitHere(boolean here, String shooter, String weapon, String target, int destiny) {
        var scn = GetScenario();
        var site = here ? scn.GetDSCard("detention") : scn.GetDSStartingLocation();
        boolean light = shooter.equals("luke");
        var firing = light ? scn.GetLSCard(shooter) : scn.GetDSCard(shooter);
        var weaponCard = light ? scn.GetLSCard(weapon) : scn.GetDSCard(weapon);
        var targetCard = light ? scn.GetDSCard(target) : scn.GetLSCard(target);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("detention"));
        scn.MoveCardsToLocation(site, firing, targetCard);
        if (weaponCard != firing) {
            scn.AttachCardsTo(firing, weaponCard);
        }
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.LSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        if (light) {
            scn.DSPass();
            scn.PrepareLSDestiny(destiny);
            scn.LSUseCardAction(weaponCard);
            scn.LSChooseCard(targetCard);
        }
        else {
            scn.PrepareDSDestiny(destiny);
            scn.DSUseCardAction(weaponCard);
            scn.DSChooseCard(targetCard);
        }
        scn.PassAllResponses();
        return targetCard.isHit();
    }

    @Test
    public void DeathStarDetentionBlockCorridorAddsOneToDarkSidesWeaponDestinyDrawsHere() {
        //test1: elsewhere; test2: here; test3: Light Side's weapon; test4: permanent weapon
        assertFalse(HitHere(false, "trooper", "dsBlaster", "luke", 3)); //test1
        assertTrue(HitHere(true, "trooper", "dsBlaster", "luke", 4)); //test2
        assertFalse(HitHere(true, "luke", "blaster", "trooper", 1)); //test3
        assertFalse(HitHere(false, "p59", "p59", "luke", 3)); //test4
        assertTrue(HitHere(true, "p59", "p59", "luke", 3)); //test4
    }
}
