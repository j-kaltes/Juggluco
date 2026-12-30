// SPDX-License-Identifier: GPL-3.0-or-later
// Standalone Linux test, from Common/src/main/cpp (JAVA_HOME only for jni.h):
// clang++ -std=gnu++26 -g -w -pthread -DWEAROS=1 -DWEAROS_MESSAGES=1 -DJUGGLUCO_APP=1 -DHAVE_NOPRCTL -I. -Ishare -Isettings -Inet -Inums -ILibAscon/inc -I$JAVA_HOME/include -I$JAVA_HOME/include/linux tests/mirror_wake_test.cpp -o /tmp/mirror_wake_test
//
// Another thread wakes the mirror, for example after onLost(), while changehost() is changing it to sending and is
// still in clearhost(). This may not crash. Compiles the real datbackup.cpp. The logprint() stub forces that order:
// when changehost() logs "clearhost(...)", another thread does the wake.
#include <atomic>
#include <cstdio>
#include <cstdlib>
#include <cstring>
#include <filesystem>
#include <string>
#include <thread>
#include <unistd.h>
#include "../datbackup.cpp"
#undef NDEBUG // config.h defines it
#include <cassert>

// Stubs for the rest of libg.so: no network, no sensor.
Settings *settings = nullptr;
Sensoren *sensors = nullptr;
std::string_view globalbasedir;
std::vector<Numdata *> numdatas;
std::mutex caliMutex;
std::atomic_bool wearmessages[maxallhosts];
time_t oldTwilioTimes = 0;
int Sensoren::deletedit = 0;
SensorGlucoseData *Sensoren::isdeleted = nullptr;
pid_t getTid() { return 1; }
void backupbase(std::string_view) {}
void showbackup() {}
bool rmInitLayout() { return false; }
void stopreceiver() {}
void startreceiver(const char *, passhost_t *, int &) {}
bool receiveractive(bool) { return true; }
void startReceiverThread(int) {}
void receivetimeout(int, int) {}
void sendtimeout(int, int) {}
void receiversockopt(int) {}
void clearnetworkcache() {}
bool getaddr(const char *, const char *, struct sockaddr_in6 *) { return true; }
int messagemakeconnection(passhost_t *, int &, crypt_t *, char) { return -1; }
int updatenums(crypt_t *, Connect *, struct changednums *, int) { return 1; }
bool numsbackupsendinit(crypt_t *, Connect *, struct changednums *, uint32_t) { return true; }
int writeStartime(crypt_t *, Connect *, const int) { return 1; }
const CaliPara *getCaliBefore(const CaliPara *f, const CaliPara *, uint32_t) { return f; }
int TCPConnect::makeconnection2withoptions(passhost_t *, char, bool, int) { return -1; }
int SensorGlucoseData::updatescan(crypt_t *, Connect *, int, int, bool, int) { return 1; }
int SensorGlucoseData::newsendhistory(crypt_t *, Connect *, int, int, bool, int) { return 1; }
int SensorGlucoseData::oldsendhistory(crypt_t *, Connect *, int, int, bool, int) { return 1; }
void SensorGlucoseData::prunedata() {}
bool Connect::sendbackup(crypt_t *) { return true; }
bool Connect::sendrender(crypt_t *, uint16_t) { return true; }
int Connect::shakehands(passhost_t *, char) { return -1; }
bool Connect::receivepassinit(passhost_t *, crypt_t *) { return true; }
bool Connect::sendcommand(crypt_t *, const unsigned char *, int) { return true; }
bool Connect::noacksendone(crypt_t *, const uint32_t) { return true; }
bool Connect::sendBlueWatch(crypt_t *, int8_t, int8_t) { return true; }
int Connect::makeconnection(passhost_t *, crypt_t *, char) { return -1; }
bool Connect::sendResetDevices(crypt_t *) { return true; }
bool Connect::sendwakeupstream(crypt_t *) { return true; }
bool Connect::activegetcommands(passhost_t *, crypt_t *) { return false; }
dataonlyptr Connect::receivedataonly_s(crypt_t *, const int) { return {}; }
bool Connect::s_noacksendcommand(crypt_t *, const unsigned char *, int) { return true; }
bool Connect::senddata(crypt_t *, const std::vector<subdata> &, std::string_view, uint16_t, const uint8_t *, int) { return true; }
bool Connect::senddata(crypt_t *, const int, const senddata_t *, const int, std::string_view, uint16_t, const uint8_t *, int) { return true; }
// ICE is not used; its class is compiled with datbackup.cpp
int hostselect(std::string_view) { return 0; }
juice_agent *createAgent(int) { return nullptr; }
bool initAgent(juice_agent *, int) { return false; }
void recreateAgents() {}
void ICE_data::setshutdown() {}
void ICEConnect::clearCandidates() {}
void ICEConnect::handleCandidates() {}
int ICE_data::receive(juice_agent_t *, char *, const int) { return -1; }
int ICE_data::senddata(juice_agent_t *, const char *, int) { return -1; }
void ICE_data::shutDown(juice_agent_t *) {}
void ICE_data::end(juice_agent_t *) {}
extern "C" void ascon_aead_cleanup(ascon_aead_ctx_t *) {}
extern "C" void resetAgent(juice_agent_t *) {}
extern "C" void juice_destroy(juice_agent_t *) {}
extern "C" juice_state_t juice_get_state(juice_agent_t *) { return {}; }
extern "C" void juice_set_log_level(juice_log_level_t) {}

static void change(bool send) {
    int res=backup->changehost(0,nullptr,nullptr,0,true,"9996",false,send,false,false,true,false,"",1,false,"test",false,true);
    assert(res==0);
}
static void wake() {
    backup->getupdatedata()->wakesender();
    backup->getupdatedata()->wakestreamsender();
}
static std::atomic_bool armed,woken;
extern "C" int logprint(const char *format,...) {
    if(strstr(format,"clearhost(%d)\n")&&armed.exchange(false)) {
        std::thread(wake).join();
        woken=true;
    }
    return 0;
}
extern "C" void LOGGERN(const char *,int) {}
extern "C" void flerror(const char *,...) {}

int main() {
    char directory[]="/tmp/juggluco-mirror-XXXXXX";
    assert(mkdtemp(directory));
    globalbasedir=directory;
    sensors=new Sensoren(globalbasedir);
    Backup::startbackup(globalbasedir);
    change(false);
    armed=true;
    change(true);
    assert(woken); // else the log line in clearhost() was changed
    assert(backup->getupdatedata()->allhosts[0].index==0&&backup->con_vars[0]);
    std::filesystem::remove_all(directory);
    std::puts("Mirror woken while it is changed to sending: passed");
    std::fflush(stdout);
    _exit(0);
}
