package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Aemon Gremm With Percussive Cannon */
public class Card_213_002_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("saber", "9_90");
                    put("lwls", "108_3");
                }},
                new HashMap<>() {{
                    put("card", "213_2");
                    put("guard", "1_170");
                    put("trooper", "1_194");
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
    public void AemonGremmWithPercussiveCannonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Aemon Gremm With Percussive Cannon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.HYLOBON, card.getSpecies());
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
            add(Keyword.CRIMSON_DAWN);
            add(Keyword.LEADER);
            add(Keyword.GUARD);
        }});
    }

    /** Aemon Gremm fires his Percussive Cannon at Luke (defense value 4) with this destiny. */
    private VirtualTableScenario GetShot(int destiny) {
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
        return scn;
    }

    @Test
    public void AemonGremmWithPercussiveCannonPermanentWeaponHitsAndMakesPowerAndForfeitMinusTwo() {
        var scn = GetShot(5);
        assertTrue(scn.GetLSCard("luke").isHit());
        assertEquals(3 - 2, scn.GetPower(scn.GetLSCard("luke")));
        assertEquals(7 - 2, scn.GetForfeit(scn.GetLSCard("luke")));
        assertFalse(GetShot(4).GetLSCard("luke").isHit());
    }

    /** This armed Luke swings at a stormtrooper-class guard (defense value of ability 1) or trooper with destinies 1 and 1; says whether it was hit. */
    private boolean IsHit(boolean permanentWeapon, boolean withGuard) {
        var scn = GetScenario();
        scn.StartGame();
        var luke = permanentWeapon ? scn.GetLSCard("lwls") : scn.GetLSCard("luke");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), withGuard ? scn.GetDSCard("guard") : scn.GetDSCard("trooper"), luke);
        if (!permanentWeapon)
            scn.AttachCardsTo(luke, scn.GetLSCard("saber"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(2);
        scn.LSUseCardAction(permanentWeapon ? luke : scn.GetLSCard("saber"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        return scn.GetDSCard("card").isHit();
    }

    @Test
    public void AemonGremmWithPercussiveCannonOpponentsWeaponDestinyDrawsHereAreMinusOneWithYourGuard() {
        //destinies 2 and 1 exceed Aemon Gremm's defense value of 2 unless each is 1 less
        assertTrue(IsHit(false, false));
        assertFalse(IsHit(false, true));
    }

    @Test
    public void AemonGremmWithPercussiveCannonOpponentsPermanentWeaponDestinyDrawsHereAreAlsoMinusOne() {
        assertTrue(IsHit(true, false));
        assertFalse(IsHit(true, true));
    }
}
