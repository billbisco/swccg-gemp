package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** FN-2199 (Nines) */
public class Card_208_031_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("blaster", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("card", "208_31"); // FN-2199 (Nines)
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FN2199NinesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("FN-2199 (Nines)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.FIRST_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.FIRST_ORDER);
            add(Icon.WARRIOR);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.STORMTROOPER);
        }});
    }

    private VirtualTableScenario GetLightsaberSwing(boolean withStormtrooper, String weapon) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard(weapon));
        if (withStormtrooper) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.EnsureLSForcePile(6);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(4);
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(scn.GetLSCard(weapon), "Fire");
        scn.LSChooseCard(scn.GetDSCard("card"));
        for (int i = 0; i < 30 && scn.IsActiveBattle() && !scn.AwaitingDSWeaponsSegmentActions() && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"), "Cancel")); ++i) scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void FN2199NinesCancelsOneLightsaberWeaponDestinyInBattleWithStormtrooper() {
        var scn = GetLightsaberSwing(true, "saber");
        scn.DSUseCardAction(scn.GetDSCard("card"), "Cancel weapon destiny");
        scn.PassAllResponses();
        assertEquals(true, scn.GetDSCard("card").isHit());
    }

    @Test
    public void FN2199NinesMayNotCancelWithoutStormtrooperOrForBlaster() {
        assertFalse(GetLightsaberSwing(false, "saber").DSCardActionAvailable(GetLightsaberSwing(false, "saber").GetDSCard("card"), "Cancel"));
        assertFalse(GetLightsaberSwing(true, "blaster").DSCardActionAvailable(GetLightsaberSwing(true, "blaster").GetDSCard("card"), "Cancel"));
    }

    private boolean IsLukeHit(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        return scn.GetLSCard("luke").isHit();
    }

    @Test
    public void FN2199NinesPermanentWeaponHitsForFreeWhenDestinyExceedsDefenseValue() {
        assertTrue(IsLukeHit(5));
        assertFalse(IsLukeHit(4));
    }
}
