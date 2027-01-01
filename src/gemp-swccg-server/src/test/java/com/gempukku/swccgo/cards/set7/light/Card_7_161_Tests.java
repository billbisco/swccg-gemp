package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_161_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rifle", "7_161");
                    put("leia", "1_17");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }}
        );
    }

    @Test
    public void LeiasBlasterRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rifle").getBlueprint();

        assertEquals("Leia's Blaster Rifle", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER_RIFLE);
        }});
    }

    @Test
    public void LeiasBlasterRifleDeploysOnLeiaForFree() {
        var scn = GetScenario();
        var rifle = scn.GetLSCard("rifle");
        var leia = scn.GetLSCard("leia");
        var han = scn.GetLSCard("han");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, leia, han);
        scn.MoveCardsToLSHand(rifle);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();

        scn.LSDeployCard(rifle);
        assertFalse(scn.LSHasCardChoiceAvailable(vader));
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertEquals(leia, rifle.getAttachedTo());
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void LeiasBlasterRifleDeploysOnYourOtherWarriorForThreeForce() {
        var scn = GetScenario();
        var rifle = scn.GetLSCard("rifle");
        var han = scn.GetLSCard("han");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, han);
        scn.MoveCardsToLSHand(rifle);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();

        scn.LSDeployCard(rifle);
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertEquals(han, rifle.getAttachedTo());
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void LeiasBlasterRifleMakesTargetHitByLeiaLost() {
        var scn = GetScenario();
        var rifle = scn.GetLSCard("rifle");
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        //test1: 6 + 1 is more than Vader's defense value of 6
        scn.MoveCardsToLocation(lsSite, leia, vader);
        scn.AttachCardsTo(leia, rifle);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(rifle, "Fire");
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, vader); //test1
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void LeiasBlasterRifleMissesWhenDestinyPlusOneOnlyEqualsDefenseValue() {
        var scn = GetScenario();
        var rifle = scn.GetLSCard("rifle");
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, leia, vader);
        scn.AttachCardsTo(leia, rifle);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(rifle, "Fire");
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertAtLocation(lsSite, vader);
        assertFalse(vader.isHit());
    }

    @Test
    public void LeiasBlasterRifleOnlyHitsWhenFiredByAnotherWarrior() {
        var scn = GetScenario();
        var rifle = scn.GetLSCard("rifle");
        var han = scn.GetLSCard("han");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, han, vader);
        scn.AttachCardsTo(han, rifle);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(rifle, "Fire");
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertAtLocation(lsSite, vader);
        assertTrue(vader.isHit());
    }
}
