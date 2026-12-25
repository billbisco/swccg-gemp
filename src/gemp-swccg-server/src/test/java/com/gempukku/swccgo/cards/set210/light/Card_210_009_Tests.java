package com.gempukku.swccgo.cards.set210.light;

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
import static org.junit.Assert.assertTrue;

/** Clone Trooper */
public class Card_210_009_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "210_9"); // Clone Trooper
                    put("card2", "210_9"); // Clone Trooper
                    put("cody", "200_6"); // Commander Cody
                    put("rifle", "1_153"); // Blaster Rifle
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CloneTrooperStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Clone Trooper", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.VIRTUAL_SET_10);
            add(Icon.EPISODE_I);
            add(Icon.WARRIOR);
            add(Icon.CLONE_ARMY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLONE_TROOPER);
        }});
    }

    @Test
    public void CloneTrooperDeploysFreeToSameSiteAsOwnCloneArmyLeader() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(2, scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), scn.GetLSCard("card"), scn.GetLSCard("card"), scn.GetDSStartingLocation(), false, null, false, 0, null, false), VirtualTableScenario.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("cody"));
        assertEquals(0, scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), scn.GetLSCard("card"), scn.GetLSCard("card"), scn.GetDSStartingLocation(), false, null, false, 0, null, false), VirtualTableScenario.epsilon);
    }

    @Test
    public void CloneTrooperDrawsBattleDestinyIfUnableToOtherwiseWithOwnClone() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(0, scn.GetLSBattleDestinyCount());
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card2"));
        assertTrue(scn.GetLSBattleDestinyCount() > 0);
    }

    @Test
    public void CloneTrooperMayRedrawWeaponDestinyWhenFiringBlaster() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetLSCard("card"), scn.GetLSCard("rifle"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.EnsureLSForcePile(2);
        scn.PrepareLSDestiny(7);
        scn.PrepareLSDestiny(0);
        scn.LSUseCardAction(scn.GetLSCard("rifle"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("trooper"));
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"), "re-draw")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"), "re-draw");
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("trooper").isHit());
    }
}
