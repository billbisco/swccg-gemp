package com.gempukku.swccgo.achievements.reach;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Twenty Power (twenty-power), Reach group, 5 points.
 * Catalog wording: "You have a character with power 20 or more."
 * <p>
 * Hem Dazon's power is 1 + cards stacked as salt. Brainiac's power is Light hand size minus Dark hand size.
 */
public class Achievement_twenty_power_Tests {
    private static final String ID = "twenty-power";

    @Test
    public void TwentyPowerCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Twenty Power", row.name());
        assertEquals("You have a character with power 20 or more.", row.description());
        assertEquals(5, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void Power20EarnsItForDarkSideOnly() {
        var scn = darkHem();
        var hem = scn.GetDSCard("hem");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hem);
        stackSalt(scn, hem, 19);
        assertEquals(20f, power(scn, hem), scn.epsilon);
        ReachNotice.phase(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void Power19EarnsNothing() {
        var scn = darkHem();
        var hem = scn.GetDSCard("hem");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hem);
        stackSalt(scn, hem, 18);
        assertEquals(19f, power(scn, hem), scn.epsilon);
        ReachNotice.phase(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void Power20EarnsItForLightSideOnly() {
        var scn = lightBrainiac();
        var brainiac = scn.GetLSCard("brainiac");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), brainiac);
        scn.MoveCardsToLSHand(lightFillers(scn, 20));
        assertEquals(20, scn.GetLSHandCount());
        assertEquals(0, scn.GetDSHandCount());
        assertEquals(20f, power(scn, brainiac), scn.epsilon);
        ReachNotice.phase(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void Power19ForLightSideEarnsNothing() {
        var scn = lightBrainiac();
        var brainiac = scn.GetLSCard("brainiac");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), brainiac);
        scn.MoveCardsToLSHand(lightFillers(scn, 19));
        assertEquals(19, scn.GetLSHandCount());
        assertEquals(0, scn.GetDSHandCount());
        assertEquals(19f, power(scn, brainiac), scn.epsilon);
        ReachNotice.phase(scn);

        awards.AssertNobodyEarned(ID);
    }

    private static void stackSalt(VirtualTableScenario scn, PhysicalCardImpl hem, int count) {
        scn.StackCardsFaceDownOn(hem, darkFillers(scn, count));
        assertEquals(count, hem.getCardsStacked().size());
    }

    private static PhysicalCardImpl[] darkFillers(VirtualTableScenario scn, int count) {
        PhysicalCardImpl[] cards = new PhysicalCardImpl[count];
        for (int i = 0; i < count; i++)
            cards[i] = scn.GetDSFiller(i + 1);
        return cards;
    }

    private static PhysicalCardImpl[] lightFillers(VirtualTableScenario scn, int count) {
        PhysicalCardImpl[] cards = new PhysicalCardImpl[count];
        for (int i = 0; i < count; i++)
            cards[i] = scn.GetLSFiller(i + 1);
        return cards;
    }

    private static float power(VirtualTableScenario scn, PhysicalCardImpl card) {
        ModifiersQuerying querying = scn.game().getModifiersQuerying();
        return querying.getPower(scn.gameState(), card);
    }

    private static VirtualTableScenario darkHem() {
        return table(new HashMap<>(), new HashMap<>() {{
            put("hem", "2_90");
        }}, 5, 25);
    }

    private static VirtualTableScenario lightBrainiac() {
        return table(new HashMap<>() {{
            put("brainiac", "1115_8");
        }}, new HashMap<>(), 25, 5);
    }

    private static VirtualTableScenario table(HashMap<String, String> light, HashMap<String, String> dark, int lightFill, int darkFill) {
        return new VirtualTableScenario(
                light,
                dark,
                lightFill,
                darkFill,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }
}
