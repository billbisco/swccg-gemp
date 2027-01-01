package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Val */
public class Card_213_043_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "213_43"); // Val
                    put("lando", "213_35"); // Captain Lando Calrissian
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("saber", "1_324"); // Vader's Lightsaber
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ValStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Val", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.SCOUT);
            add(Keyword.SMUGGLER);
            add(Keyword.THIEF);
        }});
    }

    private VirtualTableScenario GetHit(String target) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard(target), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard(target).isHit());
        scn.SkipToDamageSegment(false);
        return scn;
    }

    @Test
    public void ValMayForfeitInPlaceOfHitSet13Smuggler() {
        var scn = GetHit("lando");
        scn.LSUseCardAction(scn.GetLSCard("card"), "Forfeit");
        scn.LSChooseCard(scn.GetLSCard("lando"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("card"));
        assertFalse(scn.GetLSCard("lando").isHit());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("lando"));
    }

    @Test
    public void ValMayNotForfeitInPlaceOfAnotherCharacter() {
        var scn = GetHit("leia");
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSDecisionAvailable("Optional responses") && scn.LSCardActionAvailable(scn.GetLSCard("card"), "Forfeit"));
    }

    private VirtualTableScenario GetShotAtVader(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void ValPermanentWeaponHitsForFreeWhenDestinyPlusOneExceedsDefenseValue() {
        var scn = GetShotAtVader(6);
        assertTrue(scn.GetDSCard("vader").isHit());
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("vader")));
    }

    @Test
    public void ValPermanentWeaponMissesWhenDestinyPlusOneEqualsDefenseValue() {
        var scn = GetShotAtVader(5);
        assertFalse(scn.GetDSCard("vader").isHit());
    }
}
